package com.airline.controller;

import com.airline.exception.BookingNotFoundException;
import com.airline.exception.FlightFullException;
import com.airline.exception.FlightNotFoundException;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.NonRefundableException;
import com.airline.exception.SeatAlreadyBookedException;
import com.airline.model.Booking;

import java.util.Locale;

/**
 * Handles booking creation, cancellation, and polymorphic refunds, catching domain
 * exceptions cleanly and displaying informative JavaFX dialogs without crashing the app.
 */
public class BookingController {
    private final MainController mainController;

    public BookingController(MainController mainController) {
        if (mainController == null) {
            throw new IllegalArgumentException("MainController cannot be null.");
        }
        this.mainController = mainController;
    }

    public Booking createBooking(String passengerId, String flightNumber, String seatNumber) {
        String outcome = null;
        try {
            Booking booking = mainController.getSystem().createBooking(passengerId, flightNumber, seatNumber);
            outcome = String.format(Locale.US, "Confirmed %s: %s on %s seat %s ($%.2f).",
                    booking.getBookingId(),
                    booking.getPassenger().getFullName(),
                    booking.getFlight().getFlightNumber(),
                    booking.getSeat().getSeatNumber(),
                    booking.calculatePrice());
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            mainController.showInfoAlert("Booking Confirmed",
                    "Booking ID: " + booking.getBookingId(),
                    booking.getPriceBreakdown());
            return booking;
        } catch (SeatAlreadyBookedException ex) {
            outcome = "Caught SeatAlreadyBookedException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Seat Unavailable",
                    "SeatAlreadyBookedException", ex.getMessage());
            return null;
        } catch (FlightFullException ex) {
            outcome = "Caught FlightFullException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Flight Full",
                    "FlightFullException", ex.getMessage());
            return null;
        } catch (FlightNotFoundException ex) {
            outcome = "Caught FlightNotFoundException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Flight Not Found",
                    "FlightNotFoundException", ex.getMessage());
            return null;
        } catch (InvalidBookingException ex) {
            outcome = "Caught InvalidBookingException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showWarningAlert("Invalid Booking",
                    "InvalidBookingException", ex.getMessage());
            return null;
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    public void cancelBooking(String bookingId) {
        String outcome = null;
        try {
            mainController.getSystem().cancelBooking(bookingId);
            outcome = "Cancelled booking " + bookingId + " and released its seat.";
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            mainController.showInfoAlert("Booking Cancelled",
                    "Booking " + bookingId + " Cancelled",
                    "The seat has been released and is now available for other passengers.");
        } catch (BookingNotFoundException ex) {
            outcome = "Caught BookingNotFoundException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Not Found", "BookingNotFoundException", ex.getMessage());
        } catch (InvalidBookingException ex) {
            outcome = "Caught InvalidBookingException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showWarningAlert("Cannot Cancel", "InvalidBookingException", ex.getMessage());
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    public void refundBooking(Booking booking) {
        if (booking == null) {
            mainController.setStatusMessage("No booking selected for refund.");
            mainController.showWarningAlert("No Selection", "No Booking Selected",
                    "Please select a booking from the table first.");
            return;
        }
        String outcome = null;
        try {
            double refunded = mainController.getSystem().processRefund(booking);
            outcome = String.format(Locale.US, "Refunded %s: $%.2f returned via Refundable interface.",
                    booking.getBookingId(), refunded);
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            mainController.showInfoAlert("Refund Processed",
                    "Booking " + booking.getBookingId() + " Refunded",
                    String.format(Locale.US, "Refund Amount: $%.2f%nPolicy: %s%nSeat %s has been released.",
                            refunded, booking.getRefundPolicy(), booking.getSeat().getSeatNumber()));
        } catch (NonRefundableException ex) {
            outcome = "Caught NonRefundableException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Refund Denied",
                    "NonRefundableException", ex.getMessage());
        } catch (InvalidBookingException ex) {
            outcome = "Caught InvalidBookingException: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showWarningAlert("Cannot Refund",
                    "InvalidBookingException", ex.getMessage());
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }
}
