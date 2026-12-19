package com.airline.model;

import com.airline.model.enums.FlightStatus;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Concrete subclass representing a domestic flight.
 * Implements {@link Refundable} with an 85% refund policy up to 24 hours before departure.
 */
public class DomesticFlight extends Flight implements Refundable {
    // ── Static Constants ──────────────────────────────────────────────────
    public static final double DOMESTIC_TAX_RATE = 0.08;
    public static final double AIRPORT_FACILITY_FEE = 15.0;
    public static final double REFUND_RATE = 0.85;
    public static final int MIN_REFUND_HOURS = 24;
    public static final int BAGGAGE_ALLOWANCE_KG = 20;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private String domesticTerminal;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default DomesticFlight.
     */
    public DomesticFlight() {
        super();
        this.domesticTerminal = "T1";
    }

    /**
     * Constructs a DomesticFlight with full route, schedule, pricing, cabin, and terminal info.
     */
    public DomesticFlight(String flightNumber,
                          Airline airline,
                          String origin,
                          String destination,
                          LocalDateTime departureTime,
                          int durationMinutes,
                          double basePrice,
                          int firstRows,
                          int businessRows,
                          int economyRows,
                          String domesticTerminal) {
        super(flightNumber, airline, origin, destination, departureTime,
                durationMinutes, basePrice, firstRows, businessRows, economyRows);
        setDomesticTerminal(domesticTerminal);
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getDomesticTerminal() {
        return domesticTerminal;
    }

    public void setDomesticTerminal(String domesticTerminal) {
        if (domesticTerminal == null || domesticTerminal.isBlank()) {
            throw new IllegalArgumentException("Domestic terminal cannot be null or blank.");
        }
        this.domesticTerminal = domesticTerminal.trim().toUpperCase(Locale.ROOT);
    }

    // ── Flight Polymorphic Overrides ──────────────────────────────────────
    @Override
    public String getFlightType() {
        return "Domestic";
    }

    @Override
    public double calculateTaxesAndFees() {
        return getBasePrice() * DomesticFlight.DOMESTIC_TAX_RATE + DomesticFlight.AIRPORT_FACILITY_FEE;
    }

    @Override
    public int getBaggageAllowanceKg() {
        return DomesticFlight.BAGGAGE_ALLOWANCE_KG;
    }

    @Override
    public String getSpecialRequirements() {
        return "National ID required; check-in 60 mins prior (Terminal " + domesticTerminal + ").";
    }

    // ── Refundable Implementation ─────────────────────────────────────────
    @Override
    public boolean isRefundEligible() {
        return getStatus() == FlightStatus.SCHEDULED
                && LocalDateTime.now().plusHours(DomesticFlight.MIN_REFUND_HOURS).isBefore(getDepartureTime());
    }

    @Override
    public double calculateRefundAmount() {
        return isRefundEligible() ? calculatePrice() * DomesticFlight.REFUND_RATE : 0.0;
    }

    @Override
    public String getRefundPolicy() {
        return String.format(Locale.US, "Domestic: %.0f%% refundable if cancelled more than %d hours before departure.",
                DomesticFlight.REFUND_RATE * 100, DomesticFlight.MIN_REFUND_HOURS);
    }
}
