package com.airline.exception;

/**
 * Thrown when a booking operation violates a business rule (e.g., missing passport
 * for an international flight, cancelled flight, or cancelling an already cancelled booking).
 */
public class InvalidBookingException extends AirlineException {
    public InvalidBookingException(String message) {
        super(message);
    }
}
