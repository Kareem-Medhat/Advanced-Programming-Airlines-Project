package com.airline.model;

import java.time.LocalDateTime;

/**
 * Concrete subclass representing a private/tour charter flight.
 * Deliberately does NOT implement {@link Refundable} to demonstrate selective interface adoption
 * (charter tickets are strictly non-refundable).
 */
public class CharterFlight extends Flight {
    // ── Static Constants ──────────────────────────────────────────────────
    public static final double DEFAULT_CHARTER_FEE = 95.0;
    public static final int BAGGAGE_ALLOWANCE_KG = 25;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private String charterOperator;
    private double charterFlatFee;
    private boolean privateLoungeIncluded;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default CharterFlight.
     */
    public CharterFlight() {
        super();
        this.charterOperator = "Default Charter Operator";
        this.charterFlatFee = CharterFlight.DEFAULT_CHARTER_FEE;
        this.privateLoungeIncluded = false;
    }

    /**
     * Constructs a CharterFlight with operator name, flat fee, and lounge access flag.
     */
    public CharterFlight(String flightNumber,
                         Airline airline,
                         String origin,
                         String destination,
                         LocalDateTime departureTime,
                         int durationMinutes,
                         double basePrice,
                         int firstRows,
                         int businessRows,
                         int economyRows,
                         String charterOperator,
                         double charterFlatFee,
                         boolean privateLoungeIncluded) {
        super(flightNumber, airline, origin, destination, departureTime,
                durationMinutes, basePrice, firstRows, businessRows, economyRows);
        setCharterOperator(charterOperator);
        setCharterFlatFee(charterFlatFee);
        this.privateLoungeIncluded = privateLoungeIncluded;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getCharterOperator() {
        return charterOperator;
    }

    public void setCharterOperator(String charterOperator) {
        if (charterOperator == null || charterOperator.isBlank()) {
            throw new IllegalArgumentException("Charter operator cannot be null or blank.");
        }
        this.charterOperator = charterOperator.trim();
    }

    public double getCharterFlatFee() {
        return charterFlatFee;
    }

    public void setCharterFlatFee(double charterFlatFee) {
        if (!Double.isFinite(charterFlatFee) || charterFlatFee < 0) {
            throw new IllegalArgumentException("Charter flat fee must be a finite non-negative number.");
        }
        this.charterFlatFee = (charterFlatFee == 0.0) ? 0.0 : charterFlatFee;
    }

    public boolean isPrivateLoungeIncluded() {
        return privateLoungeIncluded;
    }

    public void setPrivateLoungeIncluded(boolean privateLoungeIncluded) {
        this.privateLoungeIncluded = privateLoungeIncluded;
    }

    // ── Flight Polymorphic Overrides ──────────────────────────────────────
    @Override
    public String getFlightType() {
        return "Charter";
    }

    @Override
    public double calculateTaxesAndFees() {
        return charterFlatFee;
    }

    @Override
    public int getBaggageAllowanceKg() {
        return CharterFlight.BAGGAGE_ALLOWANCE_KG;
    }

    @Override
    public String getSpecialRequirements() {
        String loungeText = privateLoungeIncluded ? "Private lounge access included" : "No lounge access";
        return "Charter operator: " + charterOperator + " voucher required; "
                + loungeText + "; STRICTLY NON-REFUNDABLE.";
    }
}
