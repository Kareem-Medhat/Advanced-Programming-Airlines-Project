package com.airline.model.enums;

/**
 * Cabin classes with their fixed surcharge over the flight's fare.
 */
public enum SeatClass {
    ECONOMY("Economy", 0.0),
    BUSINESS("Business", 120.0),
    FIRST("First Class", 280.0);

    private final String displayName;
    private final double surcharge;

    SeatClass(String displayName, double surcharge) {
        this.displayName = displayName;
        this.surcharge = surcharge;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getSurcharge() {
        return surcharge;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
