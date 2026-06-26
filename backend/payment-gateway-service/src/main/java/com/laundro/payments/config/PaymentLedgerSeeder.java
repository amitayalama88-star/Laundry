package com.laundro.payments.config;

import com.laundro.payments.domain.AccountKind;
import com.laundro.payments.service.LedgerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PaymentLedgerSeeder implements CommandLineRunner {
    private final LedgerService ledgerService;

    public PaymentLedgerSeeder(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @Override
    public void run(String... args) {
        ledgerService.account(LedgerService.PLATFORM_HOLDING, AccountKind.PLATFORM_HOLDING, null);
        ledgerService.account(LedgerService.PLATFORM_REVENUE, AccountKind.PLATFORM_REVENUE, null);
        ledgerService.account(LedgerService.REFUND_RESERVE, AccountKind.REFUND_RESERVE, null);
        ledgerService.account(LedgerService.ADJUSTMENT_RESERVE, AccountKind.ADJUSTMENT_RESERVE, null);
    }
}
