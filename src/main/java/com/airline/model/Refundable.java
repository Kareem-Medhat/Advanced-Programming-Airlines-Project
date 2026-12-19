package com.airline.model;

/**
 * Capability interface for items that support refund eligibility checks and refund calculations.
 * Intentionally NOT implemented by {@link CharterFlight} to demonstrate selective interface adoption.
 */
public interface Refundable {
    /**
     * Indicates whether this item is currently eligible for a refund.
     *
     * @return true if refundable now, false otherwise
     */
    boolean isRefundEligible();

    /**
     * Computes the refundable amount if eligible, or 0.0 otherwise.
     *
     * @return refund amount in currency units
     */
    double calculateRefundAmount();

    /**
     * Describes the refund policy applied to this item.
     *
     * @return human-readable refund policy description
     */
    String getRefundPolicy();
}
