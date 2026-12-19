package com.airline.exception;

/**
 * Thrown when a flight cannot be located by its flight number.
 */
public class FlightNotFoundException extends AirlineException {
    private final String flightNumber;

    public FlightNotFoundException(String flightNumber) {
        super("Flight '" + flightNumber + "' was not found.");
        this.flightNumber = flightNumber;
    }

    public String getFlightNumber() {
        return flightNumber;
    }
}
