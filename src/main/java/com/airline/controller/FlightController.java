package com.airline.controller;

import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.service.DataPersistence;
import com.airline.service.ReservationSystem;
import com.airline.service.SortUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

/**
 * Handles flight filtering, generic sorting ({@code Arrays.sort}), flight creation,
 * and CSV exports with structured {@code try/catch/finally} error handling.
 */
public class FlightController {
    private final MainController mainController;

    public FlightController(MainController mainController) {
        if (mainController == null) {
            throw new IllegalArgumentException("MainController cannot be null.");
        }
        this.mainController = mainController;
    }

    public List<Flight> getAllFlights() {
        return mainController.getSystem().getFlights();
    }

    public List<Flight> searchFlights(String origin, String destination, String airlineCode, String flightType) {
        return mainController.getSystem().searchFlights(origin, destination, airlineCode, flightType);
    }

    /**
     * Sorts flights using the generic sort method wrapping {@link java.util.Arrays#sort(Object[])}.
     */
    public Flight[] sortFlightsByPriceGeneric() {
        Flight[] sorted = mainController.getSystem().getSortedFlights();
        mainController.setStatusMessage(
                "Sorted " + sorted.length + " flights using genericSort(Flight[]) -> Arrays.sort (by total price).");
        return sorted;
    }

    public Flight[] sortFlightsByDeparture() {
        Flight[] sorted = mainController.getSystem()
                .getSortedFlights(Comparator.comparing(Flight::getDepartureTime));
        mainController.setStatusMessage(
                "Sorted " + sorted.length + " flights by departure time using Comparator.");
        return sorted;
    }

    public Flight[] sortFlightsByAvailableSeats() {
        Flight[] sorted = mainController.getSystem()
                .getSortedFlights(Comparator.comparingInt(Flight::getAvailableSeatCount).reversed());
        mainController.setStatusMessage(
                "Sorted " + sorted.length + " flights by available seats (highest first).");
        return sorted;
    }

    /**
     * Sorts the supplied list of flights using {@link SortUtils} without discarding active filters.
     */
    public Flight[] sortFlights(List<Flight> flightsToSort, Comparator<Flight> comparator, String description) {
        Flight[] array = (flightsToSort == null) ? new Flight[0] : flightsToSort.toArray(new Flight[0]);
        if (comparator == null) {
            SortUtils.genericSort(array);
        } else {
            SortUtils.genericSort(array, comparator);
        }
        mainController.setStatusMessage("Sorted " + array.length + " flight(s) " + description + ".");
        return array;
    }

    public boolean createDomesticFlight(String flightNumber,
                                        Airline airline,
                                        String origin,
                                        String destination,
                                        String departureText,
                                        String durationText,
                                        String basePriceText,
                                        String terminal) {
        String outcome = null;
        try {
            LocalDateTime departure = parseDateTime(departureText);
            int duration = parseIntStrict(durationText, "Duration");
            double basePrice = parseFiniteDouble(basePriceText, "Base Price");

            DomesticFlight flight = new DomesticFlight(
                    flightNumber, airline, origin, destination,
                    departure, duration, basePrice, 1, 1, 2, terminal);
            mainController.getSystem().addFlight(flight);
            outcome = "Added Domestic Flight " + flight.getFlightNumber() + ".";
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            return true;
        } catch (NumberFormatException ex) {
            outcome = "Invalid numeric value: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Input Error", "NumberFormatException",
                    "Duration must be an integer and Base Price must be a finite number.\nDetails: " + ex.getMessage());
            return false;
        } catch (DateTimeParseException ex) {
            outcome = "Invalid departure date/time format.";
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Input Error", "DateTimeParseException",
                    "Use format yyyy-MM-dd HH:mm (for example: 2026-12-30 14:30).");
            return false;
        } catch (IllegalArgumentException ex) {
            outcome = "Validation failed: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Validation Error", "IllegalArgumentException", ex.getMessage());
            return false;
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    public boolean createInternationalFlight(String flightNumber,
                                             Airline airline,
                                             String origin,
                                             String destination,
                                             String departureText,
                                             String durationText,
                                             String basePriceText,
                                             boolean visaRequired,
                                             boolean mealIncluded,
                                             String customsFeeText) {
        String outcome = null;
        try {
            LocalDateTime departure = parseDateTime(departureText);
            int duration = parseIntStrict(durationText, "Duration");
            double basePrice = parseFiniteDouble(basePriceText, "Base Price");
            double customsFee = parseFiniteDouble(customsFeeText, "Customs Fee");

            InternationalFlight flight = new InternationalFlight(
                    flightNumber, airline, origin, destination,
                    departure, duration, basePrice, 1, 1, 2,
                    visaRequired, mealIncluded, customsFee);
            mainController.getSystem().addFlight(flight);
            outcome = "Added International Flight " + flight.getFlightNumber() + ".";
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            return true;
        } catch (NumberFormatException ex) {
            outcome = "Invalid numeric value: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Input Error", "NumberFormatException",
                    "Duration, Base Price, and Customs Fee must be valid finite numbers.\nDetails: " + ex.getMessage());
            return false;
        } catch (DateTimeParseException ex) {
            outcome = "Invalid departure date/time format.";
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Input Error", "DateTimeParseException",
                    "Use format yyyy-MM-dd HH:mm (for example: 2026-12-30 14:30).");
            return false;
        } catch (IllegalArgumentException ex) {
            outcome = "Validation failed: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Validation Error", "IllegalArgumentException", ex.getMessage());
            return false;
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    public boolean createCharterFlight(String flightNumber,
                                       Airline airline,
                                       String origin,
                                       String destination,
                                       String departureText,
                                       String durationText,
                                       String basePriceText,
                                       String operator,
                                       String charterFeeText,
                                       boolean privateLounge) {
        String outcome = null;
        try {
            LocalDateTime departure = parseDateTime(departureText);
            int duration = parseIntStrict(durationText, "Duration");
            double basePrice = parseFiniteDouble(basePriceText, "Base Price");
            double charterFee = parseFiniteDouble(charterFeeText, "Charter Fee");

            CharterFlight flight = new CharterFlight(
                    flightNumber, airline, origin, destination,
                    departure, duration, basePrice, 0, 1, 3,
                    operator, charterFee, privateLounge);
            mainController.getSystem().addFlight(flight);
            outcome = "Added Charter Flight " + flight.getFlightNumber() + ".";
            mainController.setStatusMessage(outcome);
            mainController.refreshAllViews();
            return true;
        } catch (NumberFormatException ex) {
            outcome = "Invalid numeric value: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Input Error", "NumberFormatException",
                    "Duration, Base Price, and Charter Fee must be valid finite numbers.\nDetails: " + ex.getMessage());
            return false;
        } catch (DateTimeParseException ex) {
            outcome = "Invalid departure date/time format.";
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Input Error", "DateTimeParseException",
                    "Use format yyyy-MM-dd HH:mm (for example: 2026-12-30 14:30).");
            return false;
        } catch (IllegalArgumentException ex) {
            outcome = "Validation failed: " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Validation Error", "IllegalArgumentException", ex.getMessage());
            return false;
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    public void exportDataToCsv() {
        ReservationSystem system = mainController.getSystem();
        Path flightsPath = Path.of("data", "flights_export.csv");
        Path bookingsPath = Path.of("data", "bookings_export.csv");
        String outcome = null;
        try {
            DataPersistence.exportFlightsCsv(system.getFlights(), flightsPath);
            DataPersistence.exportBookingsCsv(system.getBookings(), bookingsPath);
            outcome = "Exported CSV reports to data/flights_export.csv and data/bookings_export.csv.";
            mainController.setStatusMessage(outcome);
            mainController.showInfoAlert("Export Successful", "CSV Reports Saved",
                    "Saved:\n- " + flightsPath.toAbsolutePath() + "\n- " + bookingsPath.toAbsolutePath());
        } catch (IOException ex) {
            outcome = "CSV export failed (IOException): " + ex.getMessage();
            mainController.setStatusMessage(outcome);
            mainController.showErrorAlert("Export Error", "IOException",
                    "Unable to write CSV files: " + ex.getMessage());
        } finally {
            if (outcome != null) {
                mainController.setStatusMessage(outcome);
            }
        }
    }

    private LocalDateTime parseDateTime(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Departure date/time cannot be blank.");
        }
        return LocalDateTime.parse(text.trim(), Flight.DISPLAY_TIME_FORMAT);
    }

    private String safeTrim(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank.");
        }
        return text.trim();
    }

    private int parseIntStrict(String text, String fieldName) {
        return Integer.parseInt(safeTrim(text, fieldName));
    }

    private double parseFiniteDouble(String text, String fieldName) {
        double value = Double.parseDouble(safeTrim(text, fieldName));
        if (!Double.isFinite(value)) {
            throw new NumberFormatException(fieldName + " must be a finite number.");
        }
        return (value == 0.0) ? 0.0 : value;
    }
}
