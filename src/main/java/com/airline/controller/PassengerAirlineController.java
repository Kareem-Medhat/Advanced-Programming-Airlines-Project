package com.airline.controller;

import com.airline.model.Airline;
import com.airline.model.Passenger;
import com.airline.model.enums.LoyaltyTier;

/**
 * Handles registering and validating passengers and airlines from the GUI.
 */
public class PassengerAirlineController {
    private final MainController mainController;

    public PassengerAirlineController(MainController mainController) {
        if (mainController == null) {
            throw new IllegalArgumentException("MainController cannot be null.");
        }
        this.mainController = mainController;
    }

    public boolean registerPassenger(String fullName,
                                     String passportNumber,
                                     String email,
                                     String phone,
                                     LoyaltyTier loyaltyTier) {
        String outcome = null;
        try {
            Passenger passenger = new Passenger(fullName, passportNumber, email, phone, loyaltyTier);
            mainController.getSystem().registerPassenger(passenger);
            outcome = "Registered passenger " + passenger.getFullName() + " (" + passenger.getPassengerId() + ").";
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            mainController.showInfoAlert("Passenger Registered",
                    passenger.getFullName(),
                    "ID: " + passenger.getPassengerId() + "\nTier: " + passenger.getLoyaltyTier());
            return true;
        } catch (IllegalArgumentException ex) {
            outcome = "Passenger registration failed: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Validation Error", "IllegalArgumentException", ex.getMessage());
            return false;
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    public boolean registerAirline(String code, String name, String country) {
        String outcome = null;
        try {
            Airline airline = new Airline(code, name, country);
            mainController.getSystem().addAirline(airline);
            outcome = "Added airline " + airline.getName() + " (" + airline.getAirlineCode() + ").";
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            mainController.showInfoAlert("Airline Added",
                    airline.toString(),
                    "Country: " + airline.getCountry());
            return true;
        } catch (IllegalArgumentException ex) {
            outcome = "Airline registration failed: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Validation Error", "IllegalArgumentException", ex.getMessage());
            return false;
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }
}
