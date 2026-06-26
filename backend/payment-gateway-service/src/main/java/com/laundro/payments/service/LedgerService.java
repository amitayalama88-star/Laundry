package com.laundro.payments.service;

import com.laundro.payments.domain.Account;
import com.laundro.payments.domain.AccountKind;
import com.laundro.payments.domain.LedgerSide;
import com.laundro.payments.domain.Transaction;
import com.laundro.payments.domain.TransactionType;
import com.laundro.payments.dto.AdminAdjustmentRequest;
import com.laundro.payments.dto.AuthorizationRequest;
import com.laundro.payments.dto.CompletionSplitRequest;
import com.laundro.payments.dto.TransactionResponse;
import com.laundro.payments.dto.WaitPenaltyRequest;
import com.laundro.payments.repository.AccountRepository;
import com.laundro.payments.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LedgerService {
    public static final String PLATFORM_HOLDING = "platform:holding";
    public static final String PLATFORM_REVENUE = "platform:revenue";
    public static final String REFUND_RESERVE = "platform:refund-reserve";
    public static final String ADJUSTMENT_RESERVE = "platform:adjustment-reserve";

    private static final int DRIVER_BASIS_POINTS = 2_500;
    private static final int SERVICER_BASIS_POINTS = 5_500;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public LedgerService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse authorize(UUID orderId, AuthorizationRequest request) {
        String key = "authorize:" + orderId;
        return idempotent(key, () -> {
            Account wallet = account("customer:%s:wallet".formatted(request.customerId()), AccountKind.CUSTOMER_WALLET, request.customerId());
            Account hold = account("customer:%s:hold".formatted(request.customerId()), AccountKind.CUSTOMER_HOLD, request.customerId());
            Transaction tx = new Transaction(orderId, TransactionType.AUTHORIZATION_HOLD, request.amountCents(), key, "Authorize customer funds.");
            tx.addEntry(wallet, LedgerSide.CREDIT, request.amountCents());
            tx.addEntry(hold, LedgerSide.DEBIT, request.amountCents());
            return persistBalanced(tx);
        });
    }

    @Transactional
    public TransactionResponse settle(UUID orderId) {
        Transaction authorization = transactionRepository.findFirstByOrderIdAndTypeOrderByCreatedAtAsc(orderId, TransactionType.AUTHORIZATION_HOLD)
                .orElseThrow(() -> new IllegalStateException("Cannot settle without authorization."));
        String key = "settle:" + orderId;
        return idempotent(key, () -> {
            Account customerHold = authorization.getEntries().stream()
                    .filter(entry -> entry.getAccount().getKind() == AccountKind.CUSTOMER_HOLD)
                    .findFirst()
                    .orElseThrow()
                    .getAccount();
            Account platformHolding = account(PLATFORM_HOLDING, AccountKind.PLATFORM_HOLDING, null);
            Transaction tx = new Transaction(orderId, TransactionType.SETTLEMENT, authorization.getAmountCents(), key, "Move customer hold into platform holding.");
            tx.addEntry(customerHold, LedgerSide.CREDIT, authorization.getAmountCents());
            tx.addEntry(platformHolding, LedgerSide.DEBIT, authorization.getAmountCents());
            return persistBalanced(tx);
        });
    }

    @Transactional
    public TransactionResponse completeSplit(UUID orderId, CompletionSplitRequest request) {
        String key = "complete-split:" + orderId;
        return idempotent(key, () -> {
            int driverCut = request.amountCents() * DRIVER_BASIS_POINTS / 10_000;
            int servicerCut = request.amountCents() * SERVICER_BASIS_POINTS / 10_000;
            int platformCut = request.amountCents() - driverCut - servicerCut;

            Account platformHolding = account(PLATFORM_HOLDING, AccountKind.PLATFORM_HOLDING, null);
            Account platformRevenue = account(PLATFORM_REVENUE, AccountKind.PLATFORM_REVENUE, null);
            Account driverPayable = account("driver:%s:payable".formatted(request.driverId()), AccountKind.DRIVER_PAYABLE, request.driverId());
            Account servicerPayable = account("servicer:%s:payable".formatted(request.servicerId()), AccountKind.SERVICER_PAYABLE, request.servicerId());

            Transaction tx = new Transaction(orderId, TransactionType.COMPLETION_SPLIT, request.amountCents(), key, "Split completed order payout.");
            tx.addEntry(platformHolding, LedgerSide.CREDIT, request.amountCents());
            tx.addEntry(driverPayable, LedgerSide.DEBIT, driverCut);
            tx.addEntry(servicerPayable, LedgerSide.DEBIT, servicerCut);
            tx.addEntry(platformRevenue, LedgerSide.DEBIT, platformCut);
            return persistBalanced(tx);
        });
    }

    @Transactional
    public TransactionResponse waitPenalty(UUID orderId, WaitPenaltyRequest request) {
        String key = "wait-penalty:" + orderId;
        return idempotent(key, () -> {
            Account customerWallet = account("customer:%s:wallet".formatted(request.customerId()), AccountKind.CUSTOMER_WALLET, request.customerId());
            Account driverPayable = account("driver:%s:payable".formatted(request.driverId()), AccountKind.DRIVER_PAYABLE, request.driverId());
            Transaction tx = new Transaction(orderId, TransactionType.WAIT_PENALTY, request.amountCents(), key, "Capture $10 door-wait penalty and pay driver immediately.");
            tx.addEntry(customerWallet, LedgerSide.CREDIT, request.amountCents());
            tx.addEntry(driverPayable, LedgerSide.DEBIT, request.amountCents());
            return persistBalanced(tx);
        });
    }

    @Transactional
    public TransactionResponse adminAdjustment(AdminAdjustmentRequest request) {
        UUID orderId = request.orderId() == null ? UUID.randomUUID() : request.orderId();
        String key = "admin:%s:%s:%d".formatted(orderId, request.type(), System.nanoTime());
        Account customerWallet = account("customer:%s:wallet".formatted(request.customerId()), AccountKind.CUSTOMER_WALLET, request.customerId());

        Transaction tx = new Transaction(orderId, request.type(), request.amountCents(), key, request.memo());
        if (request.type() == TransactionType.PARTIAL_REFUND) {
            Account refundReserve = account(REFUND_RESERVE, AccountKind.REFUND_RESERVE, null);
            tx.addEntry(refundReserve, LedgerSide.CREDIT, request.amountCents());
            tx.addEntry(customerWallet, LedgerSide.DEBIT, request.amountCents());
        } else {
            Account adjustmentReserve = account(ADJUSTMENT_RESERVE, AccountKind.ADJUSTMENT_RESERVE, null);
            tx.addEntry(adjustmentReserve, LedgerSide.CREDIT, request.amountCents());
            tx.addEntry(customerWallet, LedgerSide.DEBIT, request.amountCents());
        }
        return TransactionResponse.from(persistBalanced(tx));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> byOrder(UUID orderId) {
        return transactionRepository.findByOrderIdOrderByCreatedAtAsc(orderId)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional
    public Account account(String code, AccountKind kind, UUID ownerId) {
        return accountRepository.findByCode(code)
                .orElseGet(() -> accountRepository.save(new Account(code, kind, ownerId)));
    }

    private TransactionResponse idempotent(String key, java.util.function.Supplier<Transaction> supplier) {
        return transactionRepository.findByIdempotencyKey(key)
                .map(TransactionResponse::from)
                .orElseGet(() -> TransactionResponse.from(supplier.get()));
    }

    private Transaction persistBalanced(Transaction transaction) {
        int debits = transaction.getEntries().stream()
                .filter(entry -> entry.getSide() == LedgerSide.DEBIT)
                .mapToInt(entry -> entry.getAmountCents())
                .sum();
        int credits = transaction.getEntries().stream()
                .filter(entry -> entry.getSide() == LedgerSide.CREDIT)
                .mapToInt(entry -> entry.getAmountCents())
                .sum();
        if (debits != credits) {
            throw new IllegalStateException("Unbalanced transaction: debits=%d credits=%d".formatted(debits, credits));
        }
        return transactionRepository.save(transaction);
    }
}
