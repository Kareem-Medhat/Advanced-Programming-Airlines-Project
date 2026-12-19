package com.airline.model;

/**
 * Cross-cutting contract for any airline entity that has a computable monetary price.
 * Implemented by unrelated classes: {@link Flight}, {@link Seat}, and {@link Booking}.
 */
public interface Priceable {
    /**
     * Calculates the total price for this item.
     *
     * @return non-negative computed price
     */
    double calculatePrice();

    /**
     * Returns a human-readable itemized breakdown of how the price is calculated.
     *
     * @return formatted price breakdown
     */
    String getPriceBreakdown();
}
