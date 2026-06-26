package com.laundro.common.model;

public enum ServiceTier {
    WASH_ONLY(6_000, "Wash Only"),
    WASH_AND_FOLD(10_000, "Wash & Fold");

    private final int priceCents;
    private final String displayName;

    ServiceTier(int priceCents, String displayName) {
        this.priceCents = priceCents;
        this.displayName = displayName;
    }

    public int getPriceCents() {
        return priceCents;
    }

    public String getDisplayName() {
        return displayName;
    }
}
