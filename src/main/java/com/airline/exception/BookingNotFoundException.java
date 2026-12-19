package com.airline.exception;

/**
 * Thrown when a booking cannot be located by its booking ID.
 */
public class BookingNotFoundException extends AirlineException {
    private final String bookingId;

    public BookingNotFoundException(String bookingId) {
        super("Booking with ID '" + bookingId + "' was not found.");
        this.bookingId = bookingId;
    }

    public String getBookingId() {
        return bookingId;
    }
}
