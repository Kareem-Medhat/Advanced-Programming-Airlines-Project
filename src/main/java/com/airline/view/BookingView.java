package com.airline.view;

import com.airline.controller.MainController;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.model.Passenger;
import com.airline.model.Seat;
import com.airline.model.enums.SeatClass;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Locale;

/**
 * Interactive airplane cabin seat map and live {@code Priceable} fare breakdown view.
 * Clicking an occupied seat allows immediate live demonstration of {@code SeatAlreadyBookedException}.
 */
public class BookingView extends VBox {
    private final MainController mainController;
    private final ComboBox<Flight> flightCombo;
    private final ComboBox<Passenger> passengerCombo;
    private final GridPane seatMapGrid;
    private final TextArea summaryArea;
    private final Label passportWarningLabel;
    private final Button confirmBtn;

    private Seat selectedSeat;
    private boolean isRefreshing;

    public BookingView(MainController mainController) {
        this.mainController = mainController;
        this.flightCombo = new ComboBox<>();
        this.passengerCombo = new ComboBox<>();
        this.seatMapGrid = new GridPane();
        this.summaryArea = new TextArea();
        this.passportWarningLabel = new Label("Passport required for International flights — booking will raise InvalidBookingException.");
        this.confirmBtn = new Button("Select a Seat to Confirm");

        setSpacing(14);
        setPadding(new Insets(22));
        getStyleClass().add("view-container");

        Label heading = new Label("Book a Seat — Interactive Cabin Map");
        heading.getStyleClass().add("view-title");

        Label subtitle = new Label("Select a flight and passenger, then click a seat. Clicking an occupied seat demonstrates SeatAlreadyBookedException.");
        subtitle.getStyleClass().add("view-subtitle");

        // Selection Bar
        HBox selectors = new HBox(14);
        selectors.getStyleClass().add("toolbar-card");
        selectors.setAlignment(Pos.CENTER_LEFT);

        flightCombo.setPrefWidth(300);
        flightCombo.setOnAction(e -> {
            if (isRefreshing) {
                return;
            }
            selectedSeat = null;
            renderSeatMap();
            updateFarePreview();
        });

        passengerCombo.setPrefWidth(300);
        passengerCombo.setOnAction(e -> {
            if (isRefreshing) {
                return;
            }
            updateFarePreview();
        });

        selectors.getChildren().addAll(
                new Label("Flight:"), flightCombo,
                new Label("Passenger:"), passengerCombo
        );

        // Main Split Area: Left Cabin Map | Right Fare Breakdown
        HBox splitPane = new HBox(18);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // Left: Cabin Map
        VBox mapCard = new VBox(12);
        mapCard.getStyleClass().add("card");
        HBox.setHgrow(mapCard, Priority.ALWAYS);

        Label mapTitle = new Label("Aircraft Cabin Layout (A & D = Window +$15 | B & C = Aisle)");
        mapTitle.getStyleClass().add("card-title");

        HBox legend = buildLegend();

        seatMapGrid.setHgap(10);
        seatMapGrid.setVgap(10);
        seatMapGrid.setAlignment(Pos.CENTER);
        seatMapGrid.setPadding(new Insets(14));

        ScrollPane mapScroll = new ScrollPane(seatMapGrid);
        mapScroll.setFitToWidth(true);
        mapScroll.getStyleClass().add("clean-scroll");
        VBox.setVgrow(mapScroll, Priority.ALWAYS);

        mapCard.getChildren().addAll(mapTitle, legend, mapScroll);

        // Right: Live Fare Breakdown & Confirm
        VBox summaryCard = new VBox(12);
        summaryCard.getStyleClass().add("card");
        summaryCard.setPrefWidth(340);
        summaryCard.setMinWidth(300);

        Label summaryTitle = new Label("Live Priceable Breakdown");
        summaryTitle.getStyleClass().add("card-title");

        summaryArea.setEditable(false);
        summaryArea.setWrapText(true);
        summaryArea.setPrefRowCount(11);
        summaryArea.getStyleClass().add("inspector-area");
        VBox.setVgrow(summaryArea, Priority.ALWAYS);

        passportWarningLabel.getStyleClass().add("warning-banner");
        passportWarningLabel.setWrapText(true);
        passportWarningLabel.setMaxWidth(Double.MAX_VALUE);
        passportWarningLabel.setVisible(false);
        passportWarningLabel.setManaged(false);

        confirmBtn.getStyleClass().add("primary-btn");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);
        confirmBtn.setDisable(true);
        confirmBtn.setOnAction(e -> handleConfirmBooking());

        Button triggerDoubleBookBtn = new Button("Test SeatAlreadyBookedException");
        triggerDoubleBookBtn.getStyleClass().add("danger-outline-btn");
        triggerDoubleBookBtn.setMaxWidth(Double.MAX_VALUE);
        triggerDoubleBookBtn.setOnAction(e -> handleTestOccupiedSeat());

        summaryCard.getChildren().addAll(summaryTitle, passportWarningLabel, summaryArea, confirmBtn, triggerDoubleBookBtn);

        splitPane.getChildren().addAll(mapCard, summaryCard);
        getChildren().addAll(heading, subtitle, selectors, splitPane);

        mainController.addRefreshListener(this::refresh);
        refresh();
    }

    private HBox buildLegend() {
        HBox legend = new HBox(14);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.getChildren().addAll(
                legendBadge("First (+$280)", "seat-first"),
                legendBadge("Business (+$120)", "seat-business"),
                legendBadge("Economy (+$0)", "seat-economy"),
                legendBadge("Selected", "seat-selected"),
                legendBadge("Booked", "seat-booked")
        );
        return legend;
    }

    private HBox legendBadge(String text, String styleClass) {
        Label swatch = new Label("  ");
        swatch.getStyleClass().addAll("legend-swatch", styleClass);
        Label lbl = new Label(text);
        lbl.getStyleClass().add("legend-label");
        HBox box = new HBox(5, swatch, lbl);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void renderSeatMap() {
        seatMapGrid.getChildren().clear();
        Flight flight = flightCombo.getValue();
        if (flight == null) {
            return;
        }

        // Column headers
        seatMapGrid.add(headerLabel("Row"), 0, 0);
        seatMapGrid.add(headerLabel("A (Win)"), 1, 0);
        seatMapGrid.add(headerLabel("B (Aisle)"), 2, 0);
        seatMapGrid.add(headerLabel("  AISLE  "), 3, 0);
        seatMapGrid.add(headerLabel("C (Aisle)"), 4, 0);
        seatMapGrid.add(headerLabel("D (Win)"), 5, 0);

        List<Seat> seats = flight.getSeats();
        int rowIndex = 1;
        for (int i = 0; i < seats.size(); i += 4) {
            int seatRowNum = (i / 4) + 1;
            SeatClass rowClass = seats.get(i).getSeatClass();

            Label rowLbl = new Label(seatRowNum + " · " + rowClass.getDisplayName().substring(0, 1));
            rowLbl.getStyleClass().add("seat-row-label");
            seatMapGrid.add(rowLbl, 0, rowIndex);

            int[] cols = {1, 2, 4, 5};
            for (int j = 0; j < 4 && (i + j) < seats.size(); j++) {
                Seat seat = seats.get(i + j);
                Button seatBtn = createSeatButton(flight, seat);
                seatMapGrid.add(seatBtn, cols[j], rowIndex);
            }
            rowIndex++;
        }
    }

    private Button createSeatButton(Flight flight, Seat seat) {
        String label = seat.getSeatNumber();
        String position = seat.isWindowSeat() ? "Window" : "Aisle";
        String tooltipText;

        if (seat.isBooked()) {
            label = seat.getSeatNumber() + " ×";
            tooltipText = String.format(Locale.US, "Seat %s (%s, %s) — Booked%nClick to demonstrate SeatAlreadyBookedException.",
                    seat.getSeatNumber(), seat.getSeatClass().getDisplayName(), position);
        } else if (selectedSeat != null && selectedSeat.equals(seat)) {
            label = seat.getSeatNumber() + " ✓";
            tooltipText = String.format(Locale.US, "Seat %s (%s, %s) — Selected (+$%.2f)",
                    seat.getSeatNumber(), seat.getSeatClass().getDisplayName(), position, seat.calculatePrice());
        } else {
            tooltipText = String.format(Locale.US, "Seat %s (%s, %s) — Available (+$%.2f)%nClick to select.",
                    seat.getSeatNumber(), seat.getSeatClass().getDisplayName(), position, seat.calculatePrice());
        }

        Button btn = new Button(label);
        btn.setPrefSize(82, 42);
        btn.getStyleClass().add("seat-btn");
        btn.setTooltip(new Tooltip(tooltipText));

        if (seat.isBooked()) {
            btn.getStyleClass().add("seat-booked");
        } else if (selectedSeat != null && selectedSeat.equals(seat)) {
            btn.getStyleClass().add("seat-selected");
        } else {
            switch (seat.getSeatClass()) {
                case FIRST -> btn.getStyleClass().add("seat-first");
                case BUSINESS -> btn.getStyleClass().add("seat-business");
                case ECONOMY -> btn.getStyleClass().add("seat-economy");
            }
        }

        btn.setOnAction(e -> {
            Passenger passenger = passengerCombo.getValue();
            if (seat.isBooked()) {
                if (passenger == null) {
                    mainController.showWarningAlert("No Selection", "No Passenger Selected",
                            "Please select a passenger before attempting to book a seat.");
                    return;
                }
                mainController.getBookingController().createBooking(
                        passenger.getPassengerId(), flight.getFlightNumber(), seat.getSeatNumber());
                return;
            }
            selectedSeat = seat;
            renderSeatMap();
            updateFarePreview();
        });
        return btn;
    }

    private Label headerLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("seat-header-label");
        return lbl;
    }

    private void updateFarePreview() {
        Flight flight = flightCombo.getValue();
        Passenger passenger = passengerCombo.getValue();
        boolean missingPassport = flight instanceof InternationalFlight
                && passenger != null && !passenger.hasPassport();
        passportWarningLabel.setVisible(missingPassport);
        passportWarningLabel.setManaged(missingPassport);

        if (flight == null || passenger == null) {
            confirmBtn.setDisable(true);
            confirmBtn.setText("Select a Seat to Confirm");
            summaryArea.setText("Select a flight and passenger to preview fare details.");
            return;
        }
        String passportText = passenger.hasPassport()
                ? passenger.getPassportNumber()
                : (flight instanceof InternationalFlight ? "MISSING (Required for International!)" : "NOT ON FILE");
        if (selectedSeat == null) {
            confirmBtn.setDisable(true);
            confirmBtn.setText("Select a Seat to Confirm");
            summaryArea.setText(String.format(Locale.US,
                    "Flight: %s (%s)%n" +
                    "Route: %s → %s%n" +
                    "Flight Fare: $%.2f%n" +
                    "Passenger: %s%n" +
                    "Passport: %s%n" +
                    "Loyalty Tier: %s%n%n" +
                    "Click an available seat on the cabin map to calculate your total.",
                    flight.getFlightNumber(), flight.getFlightType(),
                    flight.getOrigin(), flight.getDestination(),
                    flight.calculatePrice(),
                    passenger.getFullName(),
                    passportText,
                    passenger.getLoyaltyTier()));
            return;
        }

        double flightFare = flight.calculatePrice();
        double seatFee = selectedSeat.calculatePrice();
        double subtotal = flightFare + seatFee;
        double discount = subtotal * passenger.getDiscountRate();
        double total = subtotal - discount;

        confirmBtn.setDisable(false);
        confirmBtn.setText("Confirm Booking (Seat " + selectedSeat.getSeatNumber() + ")");

        summaryArea.setText(String.format(Locale.US,
                "Flight: %s (%s)%n" +
                "Route: %s → %s%n" +
                "Flight Fare: $%.2f%n" +
                "  (Base $%.2f + Taxes/Fees $%.2f)%n%n" +
                "Selected Seat: %s (%s%s)%n" +
                "Seat Charge: $%.2f%n%n" +
                "Subtotal: $%.2f%n" +
                "Loyalty Discount (%s): -$%.2f%n" +
                "──────────────────────────%n" +
                "TOTAL DUE: $%.2f%n%n" +
                "Passport: %s",
                flight.getFlightNumber(), flight.getFlightType(),
                flight.getOrigin(), flight.getDestination(),
                flightFare, flight.getBasePrice(), flight.calculateTaxesAndFees(),
                selectedSeat.getSeatNumber(),
                selectedSeat.getSeatClass().getDisplayName(),
                selectedSeat.isWindowSeat() ? ", Window" : ", Aisle",
                seatFee,
                subtotal,
                passenger.getLoyaltyTier().getDisplayName(), discount,
                total,
                passportText));
    }

    private void handleConfirmBooking() {
        Flight flight = flightCombo.getValue();
        Passenger passenger = passengerCombo.getValue();
        if (flight == null || passenger == null || selectedSeat == null) {
            mainController.showWarningAlert("Incomplete Selection", "Missing Booking Details",
                    "Please choose a flight, a passenger, and an available seat.");
            return;
        }
        String seatNum = selectedSeat.getSeatNumber();
        if (mainController.getBookingController().createBooking(
                passenger.getPassengerId(), flight.getFlightNumber(), seatNum) != null) {
            selectedSeat = null;
            renderSeatMap();
            updateFarePreview();
        }
    }

    private void handleTestOccupiedSeat() {
        Flight flight = flightCombo.getValue();
        Passenger passenger = passengerCombo.getValue();
        if (flight == null || passenger == null) {
            mainController.showWarningAlert("Incomplete Selection", "Missing Selection",
                    "Please select both a flight and a passenger first.");
            return;
        }
        for (Seat seat : flight.getSeats()) {
            if (seat.isBooked()) {
                mainController.getBookingController().createBooking(
                        passenger.getPassengerId(), flight.getFlightNumber(), seat.getSeatNumber());
                return;
            }
        }
        mainController.showInfoAlert("No Occupied Seat", "Flight Has No Booked Seats",
                "Book one seat on this flight first, then try clicking it again to trigger SeatAlreadyBookedException.");
    }

    private void refresh() {
        isRefreshing = true;
        try {
            Flight prevFlight = flightCombo.getValue();
            Passenger prevPassenger = passengerCombo.getValue();

            flightCombo.setItems(FXCollections.observableArrayList(mainController.getSystem().getFlights()));
            passengerCombo.setItems(FXCollections.observableArrayList(mainController.getSystem().getPassengers()));

            if (prevFlight != null && flightCombo.getItems().contains(prevFlight)) {
                flightCombo.setValue(prevFlight);
            } else if (!flightCombo.getItems().isEmpty()) {
                flightCombo.setValue(flightCombo.getItems().get(0));
                selectedSeat = null;
            } else {
                selectedSeat = null;
            }

            if (prevPassenger != null && passengerCombo.getItems().contains(prevPassenger)) {
                passengerCombo.setValue(prevPassenger);
            } else if (!passengerCombo.getItems().isEmpty()) {
                passengerCombo.setValue(passengerCombo.getItems().get(0));
            }

            if (selectedSeat != null && selectedSeat.isBooked()) {
                selectedSeat = null;
            }
        } finally {
            isRefreshing = false;
        }
        renderSeatMap();
        updateFarePreview();
    }
}
