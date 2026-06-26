package com.laundro.payments.domain;

public enum AccountKind {
    CUSTOMER_WALLET,
    CUSTOMER_HOLD,
    PLATFORM_HOLDING,
    PLATFORM_REVENUE,
    DRIVER_PAYABLE,
    SERVICER_PAYABLE,
    REFUND_RESERVE,
    ADJUSTMENT_RESERVE
}
