package com.airline.view;

import com.airline.controller.MainController;
import com.airline.model.Airline;
import com.airline.model.Booking;
import com.airline.model.Passenger;
import com.airline.model.enums.LoyaltyTier;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Tabbed management view for registering and browsing passengers and airlines.
 */
public class PassengersAirlinesView extends VBox {
    private final MainController mainController;
    private final TableView<Passenger> passengerTable;
    private final ListView<String> passengerBookingsList;
    private final TableView<Airline> airlineTable;

    public PassengersAirlinesView(MainController mainController) {
        this.mainController = mainController;
        this.passengerTable = new TableView<>();
        this.passengerBookingsList = new ListView<>();
        this.airlineTable = new TableView<>();

        setSpacing(14);
        setPadding(new Insets(22));
        getStyleClass().add("view-container");

        Label heading = new Label("Passengers & Airlines Registry");
        heading.getStyleClass().add("view-title");

        Label subtitle = new Label("Register new passengers (leave passport blank to test domestic-only booking validation) or partner airlines.");
        subtitle.getStyleClass().add("view-subtitle");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Tab passengersTab = new Tab("Passengers", buildPassengersTab());
        Tab airlinesTab = new Tab("Airlines", buildAirlinesTab());
        tabs.getTabs().addAll(passengersTab, airlinesTab);

        getChildren().addAll(heading, subtitle, tabs);

        mainController.addRefreshListener(this::refresh);
        refresh();
    }

    private VBox buildPassengersTab() {
        VBox pane = new VBox(14);
        pane.setPadding(new Insets(16, 4, 4, 4));

        // Registration Form
        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");
        Label formTitle = new Label("Register New Passenger");
        formTitle.getStyleClass().add("card-title");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField passportField = new TextField();
        passportField.setPromptText("Optional (leave blank for domestic)");
        TextField emailField = new TextField();
        emailField.setPromptText("name@example.com");
        TextField phoneField = new TextField();
        phoneField.setPromptText("+20-100-000-0000");
        ComboBox<LoyaltyTier> tierCombo = new ComboBox<>(FXCollections.observableArrayList(LoyaltyTier.values()));
        tierCombo.setValue(LoyaltyTier.STANDARD);

        Button registerBtn = new Button("Register Passenger");
        registerBtn.getStyleClass().add("primary-btn");
        Runnable submitPassenger = () -> {
            boolean ok = mainController.getPassengerAirlineController().registerPassenger(
                    nameField.getText(), passportField.getText(),
                    emailField.getText(), phoneField.getText(), tierCombo.getValue());
            if (ok) {
                nameField.clear();
                passportField.clear();
                emailField.clear();
                phoneField.clear();
                tierCombo.setValue(LoyaltyTier.STANDARD);
            }
        };
        registerBtn.setOnAction(e -> submitPassenger.run());
        nameField.setOnAction(e -> submitPassenger.run());
        passportField.setOnAction(e -> submitPassenger.run());
        emailField.setOnAction(e -> submitPassenger.run());
        phoneField.setOnAction(e -> submitPassenger.run());

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Passport #:"), 2, 0);
        grid.add(passportField, 3, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 2, 1);
        grid.add(phoneField, 3, 1);
        grid.add(new Label("Loyalty Tier:"), 0, 2);
        grid.add(tierCombo, 1, 2);
        grid.add(registerBtn, 3, 2);

        formCard.getChildren().addAll(formTitle, grid);

        // Split: Passengers table + booking history
        HBox bottomSplit = new HBox(14);
        VBox.setVgrow(bottomSplit, Priority.ALWAYS);

        configurePassengerTable();
        HBox.setHgrow(passengerTable, Priority.ALWAYS);

        VBox historyCard = new VBox(8);
        historyCard.getStyleClass().add("card");
        historyCard.setPrefWidth(340);
        Label histTitle = new Label("Selected Passenger Bookings");
        histTitle.getStyleClass().add("card-title");
        Label histPlaceholder = new Label("Select a passenger to view their booking history.");
        histPlaceholder.getStyleClass().add("empty-placeholder");
        histPlaceholder.setWrapText(true);
        passengerBookingsList.setPlaceholder(histPlaceholder);
        VBox.setVgrow(passengerBookingsList, Priority.ALWAYS);
        historyCard.getChildren().addAll(histTitle, passengerBookingsList);

        passengerTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> updateBookingHistory(n));

        bottomSplit.getChildren().addAll(passengerTable, historyCard);
        pane.getChildren().addAll(formCard, bottomSplit);
        return pane;
    }

    private VBox buildAirlinesTab() {
        VBox pane = new VBox(14);
        pane.setPadding(new Insets(16, 4, 4, 4));

        HBox formCard = new HBox(12);
        formCard.getStyleClass().add("toolbar-card");
        formCard.setAlignment(Pos.CENTER_LEFT);

        TextField codeField = new TextField();
        codeField.setPromptText("Code (e.g. QR)");
        codeField.setPrefWidth(120);
        TextField nameField = new TextField();
        nameField.setPromptText("Airline Name");
        nameField.setPrefWidth(200);
        TextField countryField = new TextField();
        countryField.setPromptText("Country");
        countryField.setPrefWidth(160);

        Button addBtn = new Button("Add Airline");
        addBtn.getStyleClass().add("primary-btn");
        Runnable submitAirline = () -> {
            boolean ok = mainController.getPassengerAirlineController().registerAirline(
                    codeField.getText(), nameField.getText(), countryField.getText());
            if (ok) {
                codeField.clear();
                nameField.clear();
                countryField.clear();
            }
        };
        addBtn.setOnAction(e -> submitAirline.run());
        codeField.setOnAction(e -> submitAirline.run());
        nameField.setOnAction(e -> submitAirline.run());
        countryField.setOnAction(e -> submitAirline.run());

        formCard.getChildren().addAll(
                new Label("Code:"), codeField,
                new Label("Name:"), nameField,
                new Label("Country:"), countryField,
                addBtn
        );

        configureAirlineTable();
        VBox.setVgrow(airlineTable, Priority.ALWAYS);

        pane.getChildren().addAll(formCard, airlineTable);
        return pane;
    }

    private void configurePassengerTable() {
        passengerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label("No passengers registered yet.");
        placeholder.getStyleClass().add("empty-placeholder");
        passengerTable.setPlaceholder(placeholder);

        TableColumn<Passenger, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getPassengerId()));

        TableColumn<Passenger, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getFullName()));

        TableColumn<Passenger, String> passCol = new TableColumn<>("Passport");
        passCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().hasPassport() ? d.getValue().getPassportNumber() : "None"));

        TableColumn<Passenger, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getEmail()));

        TableColumn<Passenger, String> tierCol = new TableColumn<>("Loyalty Tier");
        tierCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getLoyaltyTier().toString()));

        TableColumn<Passenger, Integer> countCol = new TableColumn<>("Bookings");
        countCol.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getBookings().size()));
        countCol.getStyleClass().add("num-col");

        passengerTable.getColumns().addAll(java.util.List.of(idCol, nameCol, passCol, emailCol, tierCol, countCol));
    }

    private void configureAirlineTable() {
        airlineTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label("No airlines registered yet.");
        placeholder.getStyleClass().add("empty-placeholder");
        airlineTable.setPlaceholder(placeholder);

        TableColumn<Airline, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getAirlineCode()));

        TableColumn<Airline, String> nameCol = new TableColumn<>("Airline Name");
        nameCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getName()));

        TableColumn<Airline, String> countryCol = new TableColumn<>("Country");
        countryCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCountry()));

        TableColumn<Airline, Integer> countCol = new TableColumn<>("Flights");
        countCol.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getFlightCount()));
        countCol.getStyleClass().add("num-col");

        airlineTable.getColumns().addAll(java.util.List.of(codeCol, nameCol, countryCol, countCol));
    }

    private void updateBookingHistory(Passenger passenger) {
        passengerBookingsList.getItems().clear();
        if (passenger == null) {
            return;
        }
        if (passenger.getBookings().isEmpty()) {
            passengerBookingsList.getItems().add("No bookings yet.");
            return;
        }
        for (Booking b : passenger.getBookings()) {
            passengerBookingsList.getItems().add(b.toString());
        }
    }

    private void refresh() {
        Passenger selected = passengerTable.getSelectionModel().getSelectedItem();
        Airline selectedAirline = airlineTable.getSelectionModel().getSelectedItem();
        passengerTable.setItems(FXCollections.observableArrayList(mainController.getSystem().getPassengers()));
        airlineTable.setItems(FXCollections.observableArrayList(mainController.getSystem().getAirlines()));
        if (selected != null) {
            passengerTable.getSelectionModel().select(selected);
        }
        updateBookingHistory(passengerTable.getSelectionModel().getSelectedItem());
        if (selectedAirline != null) {
            airlineTable.getSelectionModel().select(selectedAirline);
        }
    }
}
