package com.airline.model.enums;

import java.util.Locale;

/**
 * Frequent-flyer loyalty tiers and their corresponding fare discount rates.
 */
public enum LoyaltyTier {
    STANDARD("Standard", 0.00),
    SILVER("Silver", 0.05),
    GOLD("Gold", 0.10),
    PLATINUM("Platinum", 0.15);

    private final String displayName;
    private final double discountRate;

    LoyaltyTier(String displayName, double discountRate) {
        this.displayName = displayName;
        this.discountRate = discountRate;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%.0f%% off)", displayName, discountRate * 100);
    }
}
