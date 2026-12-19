package com.airline.exception;

/**
 * Base checked exception for all domain errors in the airline reservation system.
 */
public class AirlineException extends Exception {
    public AirlineException(String message) {
        super(message);
    }

    public AirlineException(String message, Throwable cause) {
        super(message, cause);
    }
}
