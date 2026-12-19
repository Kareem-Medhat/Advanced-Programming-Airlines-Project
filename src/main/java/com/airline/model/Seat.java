package com.airline.model;

import com.airline.exception.SeatAlreadyBookedException;
import com.airline.model.enums.SeatClass;

import java.util.Locale;
import java.util.Objects;

/**
 * Represents a single physical seat belonging to a flight.
 * Implements {@link Priceable} to compute class and window surcharges.
 */
public class Seat implements Priceable {
    // ── Static Constants ──────────────────────────────────────────────────
    public static final double WINDOW_SEAT_FEE = 15.0;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private final String seatNumber;
    private SeatClass seatClass;
    private boolean windowSeat;
    private boolean booked;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default Economy aisle seat.
     */
    public Seat() {
        this("1B", SeatClass.ECONOMY, false);
    }

    /**
     * Constructs a seat with the specified seat number, cabin class, and window flag.
     */
    public Seat(String seatNumber, SeatClass seatClass, boolean windowSeat) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("Seat number cannot be null or blank.");
        }
        this.seatNumber = seatNumber.trim().toUpperCase(Locale.ROOT);
        setSeatClass(seatClass);
        this.windowSeat = windowSeat;
        this.booked = false;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatClass getSeatClass() {
        return seatClass;
    }

    public void setSeatClass(SeatClass seatClass) {
        if (seatClass == null) {
            throw new IllegalArgumentException("Seat class cannot be null.");
        }
        this.seatClass = seatClass;
    }

    public boolean isWindowSeat() {
        return windowSeat;
    }

    public void setWindowSeat(boolean windowSeat) {
        this.windowSeat = windowSeat;
    }

    public boolean isBooked() {
        return booked;
    }

    // ── Domain Methods ────────────────────────────────────────────────────
    /**
     * Reserves this seat for the specified flight.
     *
     * @throws SeatAlreadyBookedException if this seat is already occupied
     */
    public void reserve(String flightNumber) throws SeatAlreadyBookedException {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number cannot be null or blank.");
        }
        String normalizedFlightNumber = flightNumber.trim();
        if (booked) {
            throw new SeatAlreadyBookedException(seatNumber, normalizedFlightNumber);
        }
        booked = true;
    }

    /**
     * Releases this seat so it becomes available again.
     */
    public void release() {
        booked = false;
    }

    // ── Priceable Implementation ──────────────────────────────────────────
    @Override
    public double calculatePrice() {
        return seatClass.getSurcharge() + (windowSeat ? Seat.WINDOW_SEAT_FEE : 0.0);
    }

    @Override
    public String getPriceBreakdown() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Seat %s (%s): $%.2f", seatNumber, seatClass.getDisplayName(), seatClass.getSurcharge()));
        if (windowSeat) {
            sb.append(String.format(Locale.US, " + Window Seat Fee: $%.2f", Seat.WINDOW_SEAT_FEE));
        }
        sb.append(String.format(Locale.US, " = $%.2f", calculatePrice()));
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%s%s) - %s",
                seatNumber,
                seatClass.getDisplayName(),
                windowSeat ? ", Window" : ", Aisle",
                booked ? "Booked" : "Available");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Seat other)) {
            return false;
        }
        return seatNumber.equalsIgnoreCase(other.seatNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatNumber.toUpperCase(Locale.ROOT));
    }
}
