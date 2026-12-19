package com.airline.exception;

/**
 * Thrown when attempting to create a booking on a flight with no available seats.
 */
public class FlightFullException extends AirlineException {
    private final String flightNumber;

    public FlightFullException(String flightNumber) {
        super("Flight " + flightNumber + " is completely full and has no available seats.");
        this.flightNumber = flightNumber;
    }

    public String getFlightNumber() {
        return flightNumber;
    }
}
