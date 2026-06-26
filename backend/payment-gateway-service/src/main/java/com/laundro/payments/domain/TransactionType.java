package com.laundro.payments.domain;

public enum TransactionType {
    AUTHORIZATION_HOLD,
    SETTLEMENT,
    COMPLETION_SPLIT,
    WAIT_PENALTY,
    ADMIN_ADJUSTMENT,
    PARTIAL_REFUND
}
