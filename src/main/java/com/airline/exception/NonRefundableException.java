package com.airline.exception;

/**
 * Thrown when attempting to refund a non-refundable booking or flight (e.g., CharterFlight).
 */
public class NonRefundableException extends AirlineException {
    public NonRefundableException(String message) {
        super(message);
    }
}
