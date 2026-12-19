package com.airline.exception;

/**
 * Thrown when attempting to book a seat that is already occupied.
 */
public class SeatAlreadyBookedException extends AirlineException {
    private final String seatNumber;
    private final String flightNumber;

    public SeatAlreadyBookedException(String seatNumber, String flightNumber) {
        super("Seat " + seatNumber + " on flight " + flightNumber + " is already booked.");
        this.seatNumber = seatNumber;
        this.flightNumber = flightNumber;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public String getFlightNumber() {
        return flightNumber;
    }
}
