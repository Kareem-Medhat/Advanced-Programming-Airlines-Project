package com.airline.controller;

import com.airline.service.ReservationSystem;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Coordinates the shared {@link ReservationSystem}, observable KPI properties (JavaFX property binding),
 * cross-view refresh callbacks, and status bar notifications.
 */
public class MainController {
    private final ReservationSystem system;
    private final List<Runnable> refreshListeners;

    private final IntegerProperty totalAirlines = new SimpleIntegerProperty();
    private final IntegerProperty totalFlights = new SimpleIntegerProperty();
    private final IntegerProperty totalPassengers = new SimpleIntegerProperty();
    private final IntegerProperty activeBookings = new SimpleIntegerProperty();
    private final StringProperty confirmedRevenueText = new SimpleStringProperty("$0.00");
    private final StringProperty statusMessage = new SimpleStringProperty("Ready — SkyLine Airline Reservation System");

    private final FlightController flightController;
    private final BookingController bookingController;
    private final PassengerAirlineController passengerAirlineController;

    public MainController(ReservationSystem system) {
        if (system == null) {
            throw new IllegalArgumentException("ReservationSystem cannot be null.");
        }
        this.system = system;
        this.refreshListeners = new ArrayList<>();
        this.flightController = new FlightController(this);
        this.bookingController = new BookingController(this);
        this.passengerAirlineController = new PassengerAirlineController(this);
        updateKpis();
    }

    public ReservationSystem getSystem() {
        return system;
    }

    public FlightController getFlightController() {
        return flightController;
    }

    public BookingController getBookingController() {
        return bookingController;
    }

    public PassengerAirlineController getPassengerAirlineController() {
        return passengerAirlineController;
    }

    public IntegerProperty totalAirlinesProperty() {
        return totalAirlines;
    }

    public IntegerProperty totalFlightsProperty() {
        return totalFlights;
    }

    public IntegerProperty totalPassengersProperty() {
        return totalPassengers;
    }

    public IntegerProperty activeBookingsProperty() {
        return activeBookings;
    }

    public StringProperty confirmedRevenueTextProperty() {
        return confirmedRevenueText;
    }

    public StringProperty statusMessageProperty() {
        return statusMessage;
    }

    public void setStatusMessage(String message) {
        statusMessage.set(message == null ? "" : message);
    }

    public void addRefreshListener(Runnable listener) {
        if (listener != null && !refreshListeners.contains(listener)) {
            refreshListeners.add(listener);
        }
    }

    public void refreshAllViews() {
        updateKpis();
        for (Runnable listener : new ArrayList<>(refreshListeners)) {
            listener.run();
        }
    }

    private void updateKpis() {
        totalAirlines.set(system.getAirlines().size());
        totalFlights.set(system.getFlights().size());
        totalPassengers.set(system.getPassengers().size());
        activeBookings.set(system.getActiveBookingCount());
        confirmedRevenueText.set(String.format(Locale.US, "$%.2f", system.calculateTotalRevenue()));
    }

    public void showInfoAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void showWarningAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
