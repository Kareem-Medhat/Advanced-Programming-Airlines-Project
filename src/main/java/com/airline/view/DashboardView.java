package com.airline.view;

import com.airline.controller.MainController;
import com.airline.model.Airline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Dashboard view displaying live-bound KPI cards (Chapter 14 property binding),
 * airline fleet overview table, and quick-action navigation buttons.
 */
public class DashboardView extends VBox {
    private final MainController mainController;
    private final TableView<Airline> airlineTable;

    public DashboardView(MainController mainController, Consumer<String> navigator) {
        this.mainController = mainController;
        this.airlineTable = new TableView<>();

        setSpacing(18);
        setPadding(new Insets(22));
        getStyleClass().add("view-container");

        Label heading = new Label("Operations Dashboard");
        heading.getStyleClass().add("view-title");

        Label desc = new Label("Live system snapshot connected directly to the ReservationSystem model via JavaFX Property Binding.");
        desc.getStyleClass().add("view-subtitle");

        // KPI Cards (bound to MainController properties)
        HBox kpiRow = new HBox(14);
        VBox airlinesCard = createKpiCard("AIRLINES", "kpi-navy");
        Label airlinesValue = (Label) airlinesCard.getChildren().get(1);
        airlinesValue.textProperty().bind(mainController.totalAirlinesProperty().asString());

        VBox flightsCard = createKpiCard("FLIGHTS", "kpi-blue");
        Label flightsValue = (Label) flightsCard.getChildren().get(1);
        flightsValue.textProperty().bind(mainController.totalFlightsProperty().asString());

        VBox passengersCard = createKpiCard("PASSENGERS", "kpi-teal");
        Label passengersValue = (Label) passengersCard.getChildren().get(1);
        passengersValue.textProperty().bind(mainController.totalPassengersProperty().asString());

        VBox bookingsCard = createKpiCard("ACTIVE BOOKINGS", "kpi-amber");
        Label bookingsValue = (Label) bookingsCard.getChildren().get(1);
        bookingsValue.textProperty().bind(mainController.activeBookingsProperty().asString());

        VBox revenueCard = createKpiCard("CONFIRMED REVENUE", "kpi-green");
        Label revenueValue = (Label) revenueCard.getChildren().get(1);
        revenueValue.textProperty().bind(mainController.confirmedRevenueTextProperty());

        for (VBox card : new VBox[]{airlinesCard, flightsCard, passengersCard, bookingsCard, revenueCard}) {
            HBox.setHgrow(card, Priority.ALWAYS);
            kpiRow.getChildren().add(card);
        }

        // Quick Actions Bar
        HBox actionsBox = new HBox(12);
        actionsBox.setAlignment(Pos.CENTER_LEFT);
        Button viewFlightsBtn = new Button("Explore Flights & Generic Sort");
        viewFlightsBtn.getStyleClass().add("primary-btn");
        viewFlightsBtn.setOnAction(e -> navigator.accept("Flights & Sort"));

        Button bookSeatBtn = new Button("Book a Seat (Interactive Map)");
        bookSeatBtn.getStyleClass().add("accent-btn");
        bookSeatBtn.setOnAction(e -> navigator.accept("Book Seat"));

        Button manageBookingsBtn = new Button("Manage Bookings & Refunds");
        manageBookingsBtn.getStyleClass().add("secondary-btn");
        manageBookingsBtn.setOnAction(e -> navigator.accept("Bookings & Refunds"));

        actionsBox.getChildren().addAll(viewFlightsBtn, bookSeatBtn, manageBookingsBtn);

        // Airline Fleet Table
        VBox tableCard = new VBox(10);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Partner Airlines & Fleet Summary");
        tableTitle.getStyleClass().add("card-title");

        configureAirlineTable();
        VBox.setVgrow(airlineTable, Priority.ALWAYS);
        tableCard.getChildren().addAll(tableTitle, airlineTable);

        getChildren().addAll(heading, desc, kpiRow, actionsBox, tableCard);

        mainController.addRefreshListener(this::refresh);
        refresh();
    }

    private VBox createKpiCard(String labelText, String accentStyleClass) {
        VBox card = new VBox(6);
        card.getStyleClass().addAll("kpi-card", accentStyleClass);

        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("kpi-label");

        Label val = new Label("0");
        val.getStyleClass().add("kpi-value");

        card.getChildren().addAll(lbl, val);
        return card;
    }

    private void configureAirlineTable() {
        airlineTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label("No partner airlines registered yet.");
        placeholder.getStyleClass().add("empty-placeholder");
        airlineTable.setPlaceholder(placeholder);

        TableColumn<Airline, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getAirlineCode()));

        TableColumn<Airline, String> nameCol = new TableColumn<>("Airline Name");
        nameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));

        TableColumn<Airline, String> countryCol = new TableColumn<>("Country");
        countryCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCountry()));

        TableColumn<Airline, Integer> countCol = new TableColumn<>("Scheduled Flights");
        countCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getFlightCount()));
        countCol.getStyleClass().add("num-col");

        airlineTable.getColumns().addAll(java.util.List.of(codeCol, nameCol, countryCol, countCol));
    }

    private void refresh() {
        airlineTable.setItems(FXCollections.observableArrayList(mainController.getSystem().getAirlines()));
    }
}
