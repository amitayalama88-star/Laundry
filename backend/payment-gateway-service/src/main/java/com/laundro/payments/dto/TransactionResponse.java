package com.laundro.payments.dto;

import com.laundro.payments.domain.LedgerEntry;
import com.laundro.payments.domain.Transaction;
import com.laundro.payments.domain.TransactionType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID orderId,
        TransactionType type,
        int amountCents,
        String idempotencyKey,
        String memo,
        Instant createdAt,
        List<EntryResponse> entries
) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getOrderId(),
                transaction.getType(),
                transaction.getAmountCents(),
                transaction.getIdempotencyKey(),
                transaction.getMemo(),
                transaction.getCreatedAt(),
                transaction.getEntries().stream().map(EntryResponse::from).toList()
        );
    }

    public record EntryResponse(String accountCode, String side, int amountCents) {
        static EntryResponse from(LedgerEntry entry) {
            return new EntryResponse(entry.getAccount().getCode(), entry.getSide().name(), entry.getAmountCents());
        }
    }
}
