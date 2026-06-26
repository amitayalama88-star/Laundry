package com.laundro.common.model;

public enum OperationalWindow {
    MORNING_PICKUP("7:00 AM", "8:00 AM"),
    EVENING_DELIVERY("6:00 PM", "10:00 PM");

    private final String startsAtLabel;
    private final String endsAtLabel;

    OperationalWindow(String startsAtLabel, String endsAtLabel) {
        this.startsAtLabel = startsAtLabel;
        this.endsAtLabel = endsAtLabel;
    }

    public String getStartsAtLabel() {
        return startsAtLabel;
    }

    public String getEndsAtLabel() {
        return endsAtLabel;
    }
}
