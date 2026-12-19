package com.airline.model;

import com.airline.model.enums.FlightStatus;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Concrete subclass representing an international flight.
 * Implements {@link Refundable} with a 75% refund policy up to 48 hours before departure.
 */
public class InternationalFlight extends Flight implements Refundable {
    // ── Static Constants ──────────────────────────────────────────────────
    public static final double INTERNATIONAL_TAX_RATE = 0.15;
    public static final double DEFAULT_CUSTOMS_FEE = 65.0;
    public static final double REFUND_RATE = 0.75;
    public static final int MIN_REFUND_HOURS = 48;
    public static final int BAGGAGE_ALLOWANCE_KG = 30;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private boolean visaRequired;
    private boolean mealServiceIncluded;
    private double customsFee;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default InternationalFlight.
     */
    public InternationalFlight() {
        super();
        this.visaRequired = true;
        this.mealServiceIncluded = true;
        this.customsFee = InternationalFlight.DEFAULT_CUSTOMS_FEE;
    }

    /**
     * Constructs an InternationalFlight with visa, meal service, and customs fee details.
     */
    public InternationalFlight(String flightNumber,
                               Airline airline,
                               String origin,
                               String destination,
                               LocalDateTime departureTime,
                               int durationMinutes,
                               double basePrice,
                               int firstRows,
                               int businessRows,
                               int economyRows,
                               boolean visaRequired,
                               boolean mealServiceIncluded,
                               double customsFee) {
        super(flightNumber, airline, origin, destination, departureTime,
                durationMinutes, basePrice, firstRows, businessRows, economyRows);
        this.visaRequired = visaRequired;
        this.mealServiceIncluded = mealServiceIncluded;
        setCustomsFee(customsFee);
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public boolean isVisaRequired() {
        return visaRequired;
    }

    public void setVisaRequired(boolean visaRequired) {
        this.visaRequired = visaRequired;
    }

    public boolean isMealServiceIncluded() {
        return mealServiceIncluded;
    }

    public void setMealServiceIncluded(boolean mealServiceIncluded) {
        this.mealServiceIncluded = mealServiceIncluded;
    }

    public double getCustomsFee() {
        return customsFee;
    }

    public void setCustomsFee(double customsFee) {
        if (!Double.isFinite(customsFee) || customsFee < 0) {
            throw new IllegalArgumentException("Customs fee must be a finite non-negative number.");
        }
        this.customsFee = (customsFee == 0.0) ? 0.0 : customsFee;
    }

    // ── Flight Polymorphic Overrides ──────────────────────────────────────
    @Override
    public String getFlightType() {
        return "International";
    }

    @Override
    public double calculateTaxesAndFees() {
        return getBasePrice() * InternationalFlight.INTERNATIONAL_TAX_RATE + customsFee;
    }

    @Override
    public int getBaggageAllowanceKg() {
        return InternationalFlight.BAGGAGE_ALLOWANCE_KG;
    }

    @Override
    public String getSpecialRequirements() {
        String visaText = visaRequired ? "Entry visa required" : "Visa on arrival / visa-free";
        String mealText = mealServiceIncluded ? "In-flight meal included" : "Meals available for purchase";
        return "Valid passport required; " + visaText + "; " + mealText + "; check-in 3 hrs prior.";
    }

    // ── Refundable Implementation ─────────────────────────────────────────
    @Override
    public boolean isRefundEligible() {
        return getStatus() == FlightStatus.SCHEDULED
                && LocalDateTime.now().plusHours(InternationalFlight.MIN_REFUND_HOURS).isBefore(getDepartureTime());
    }

    @Override
    public double calculateRefundAmount() {
        return isRefundEligible() ? calculatePrice() * InternationalFlight.REFUND_RATE : 0.0;
    }

    @Override
    public String getRefundPolicy() {
        return String.format(Locale.US, "International: %.0f%% refundable if cancelled more than %d hours before departure.",
                InternationalFlight.REFUND_RATE * 100, InternationalFlight.MIN_REFUND_HOURS);
    }
}
