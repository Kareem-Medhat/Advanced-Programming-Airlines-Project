package com.airline.model;

import com.airline.exception.InvalidBookingException;
import com.airline.exception.NonRefundableException;
import com.airline.model.enums.BookingStatus;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

/**
 * Links a {@link Passenger}, a {@link Flight}, and a {@link Seat}.
 * Implements both {@link Priceable} and {@link Refundable}.
 * Note: total price is NOT stored as a derived field; it is always computed dynamically
 * from the flight fare, seat surcharge, and passenger loyalty discount.
 */
public class Booking implements Priceable, Refundable {
    // ── Static Fields ─────────────────────────────────────────────────────
    private static int nextBookingSeq = 1001;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private final String bookingId;
    private final Passenger passenger;
    private final Flight flight;
    private final Seat seat;
    private final LocalDateTime bookingTime;
    private BookingStatus status;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default Booking instance using default domain entities.
     */
    public Booking() {
        this(Booking.generateNextId(), new Passenger(), new DomesticFlight(), new Seat(), LocalDateTime.now());
    }

    /**
     * Constructs a confirmed Booking with an auto-generated booking ID and current timestamp.
     */
    public Booking(Passenger passenger, Flight flight, Seat seat) {
        this(Booking.generateNextId(), passenger, flight, seat, LocalDateTime.now());
    }

    /**
     * Constructs a confirmed Booking with explicit booking ID and timestamp.
     */
    public Booking(String bookingId,
                   Passenger passenger,
                   Flight flight,
                   Seat seat,
                   LocalDateTime bookingTime) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be null or blank.");
        }
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger cannot be null.");
        }
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null.");
        }
        if (seat == null) {
            throw new IllegalArgumentException("Seat cannot be null.");
        }
        if (bookingTime == null) {
            throw new IllegalArgumentException("Booking time cannot be null.");
        }
        this.bookingId = bookingId.trim().toUpperCase(Locale.ROOT);
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.bookingTime = bookingTime;
        this.status = BookingStatus.CONFIRMED;
    }

    // ── Static Helper ─────────────────────────────────────────────────────
    public static String generateNextId() {
        return "BK-" + (Booking.nextBookingSeq++);
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getBookingId() {
        return bookingId;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public Seat getSeat() {
        return seat;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    // ── Domain State Transitions ──────────────────────────────────────────
    /**
     * Cancels a confirmed booking and releases its reserved seat.
     */
    public void cancel() throws InvalidBookingException {
        if (status != BookingStatus.CONFIRMED) {
            throw new InvalidBookingException(
                    "Booking " + bookingId + " cannot be cancelled because its status is " + status.getDisplayName() + ".");
        }
        seat.release();
        status = BookingStatus.CANCELLED;
    }

    /**
     * Marks a confirmed refundable booking as refunded and releases its reserved seat.
     */
    public void markRefunded() throws InvalidBookingException, NonRefundableException {
        if (status != BookingStatus.CONFIRMED) {
            throw new InvalidBookingException(
                    "Booking " + bookingId + " cannot be refunded because its status is " + status.getDisplayName() + ".");
        }
        if (!isRefundEligible()) {
            throw new NonRefundableException(
                    "Booking " + bookingId + " is not eligible for refund. " + getRefundPolicy());
        }
        seat.release();
        status = BookingStatus.REFUNDED;
    }

    // ── Priceable Implementation ──────────────────────────────────────────
    @Override
    public double calculatePrice() {
        double subtotal = flight.calculatePrice() + seat.calculatePrice();
        return subtotal * (1.0 - passenger.getDiscountRate());
    }

    @Override
    public String getPriceBreakdown() {
        double flightFare = flight.calculatePrice();
        double seatFee = seat.calculatePrice();
        double subtotal = flightFare + seatFee;
        double discount = subtotal * passenger.getDiscountRate();
        return String.format(Locale.US,
                "Flight Fare (%s): $%.2f%n" +
                "Seat %s (%s%s): $%.2f%n" +
                "Subtotal: $%.2f%n" +
                "Loyalty Discount (%s - %.0f%%): -$%.2f%n" +
                "Total Due: $%.2f",
                flight.getFlightType(), flightFare,
                seat.getSeatNumber(), seat.getSeatClass().getDisplayName(),
                seat.isWindowSeat() ? ", Window" : ", Aisle", seatFee,
                subtotal,
                passenger.getLoyaltyTier().getDisplayName(), passenger.getDiscountRate() * 100, discount,
                calculatePrice());
    }

    // ── Refundable Implementation ─────────────────────────────────────────
    @Override
    public boolean isRefundEligible() {
        return status == BookingStatus.CONFIRMED
                && flight instanceof Refundable refundableFlight
                && refundableFlight.isRefundEligible();
    }

    @Override
    public double calculateRefundAmount() {
        if (!isRefundEligible()) {
            return 0.0;
        }
        double flightPrice = flight.calculatePrice();
        double refundRatio;
        if (flightPrice <= 0.0) {
            if (flight instanceof DomesticFlight) {
                refundRatio = DomesticFlight.REFUND_RATE;
            } else if (flight instanceof InternationalFlight) {
                refundRatio = InternationalFlight.REFUND_RATE;
            } else {
                refundRatio = 0.0;
            }
        } else {
            Refundable refundableFlight = (Refundable) flight;
            refundRatio = refundableFlight.calculateRefundAmount() / flightPrice;
        }
        return calculatePrice() * refundRatio;
    }

    @Override
    public String getRefundPolicy() {
        if (flight instanceof Refundable refundableFlight) {
            return refundableFlight.getRefundPolicy();
        }
        return "Non-refundable (" + flight.getFlightType() + " flight).";
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %s | %s Seat %s | $%.2f [%s]",
                bookingId, passenger.getFullName(), flight.getFlightNumber(),
                seat.getSeatNumber(), calculatePrice(), status.getDisplayName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Booking other)) {
            return false;
        }
        return bookingId.equalsIgnoreCase(other.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId.toUpperCase(Locale.ROOT));
    }
}
