package com.airline.view;

import com.airline.controller.MainController;
import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.Flight;
import com.airline.model.Refundable;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Displays flights in a filterable TableView with one-click generic sorting ({@code Arrays.sort}),
 * an Add Flight modal dialog, and a live Polymorphism Inspector panel.
 */
public class FlightsView extends VBox {
    private static final String DEFAULT_INSPECTOR_TEXT =
            "Click any flight in the table to inspect its runtime subclass, polymorphic calculatePrice() breakdown, special requirements, and Refundable interface policy.";

    private final MainController mainController;
    private final TableView<Flight> flightsTable;
    private final TextField originFilterField;
    private final TextField destFilterField;
    private final ComboBox<String> typeFilterCombo;
    private final TextArea inspectorArea;
    private final Label flightCountLabel;
    private final List<Button> sortButtons;

    public FlightsView(MainController mainController) {
        this.mainController = mainController;
        this.flightsTable = new TableView<>();
        this.originFilterField = new TextField();
        this.destFilterField = new TextField();
        this.typeFilterCombo = new ComboBox<>();
        this.inspectorArea = new TextArea();
        this.flightCountLabel = new Label();
        this.sortButtons = new java.util.ArrayList<>();

        setSpacing(14);
        setPadding(new Insets(22));
        getStyleClass().add("view-container");

        Label heading = new Label("Flights & Generic Sorting");
        heading.getStyleClass().add("view-title");

        Label subtitle = new Label("Mixed Domestic, International, and Charter flights stored polymorphically as Flight objects and sorted with Arrays.sort.");
        subtitle.getStyleClass().add("view-subtitle");

        // Filter Bar
        HBox filterBar = new HBox(10);
        filterBar.getStyleClass().add("toolbar-card");
        filterBar.setAlignment(Pos.CENTER_LEFT);

        originFilterField.setPromptText("Origin (e.g. CAI)");
        originFilterField.setPrefWidth(130);
        originFilterField.setOnAction(e -> applyFilter());
        destFilterField.setPromptText("Destination (e.g. DXB)");
        destFilterField.setPrefWidth(150);
        destFilterField.setOnAction(e -> applyFilter());

        typeFilterCombo.getItems().addAll("All", "Domestic", "International", "Charter");
        typeFilterCombo.setValue("All");
        typeFilterCombo.setOnAction(e -> applyFilter());

        Button searchBtn = new Button("Filter");
        searchBtn.getStyleClass().add("secondary-btn");
        searchBtn.setOnAction(e -> applyFilter());

        Button clearBtn = new Button("Clear");
        clearBtn.getStyleClass().add("secondary-btn");
        clearBtn.setOnAction(e -> {
            originFilterField.clear();
            destFilterField.clear();
            typeFilterCombo.setValue("All");
            refresh();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addFlightBtn = new Button("+ Add Flight");
        addFlightBtn.getStyleClass().add("accent-btn");
        addFlightBtn.setOnAction(e -> openAddFlightDialog());

        filterBar.getChildren().addAll(
                new Label("Origin:"), originFilterField,
                new Label("Dest:"), destFilterField,
                new Label("Type:"), typeFilterCombo,
                searchBtn, clearBtn, spacer, addFlightBtn
        );

        // Sort Controls Bar
        HBox sortBar = new HBox(10);
        sortBar.setAlignment(Pos.CENTER_LEFT);

        Button genericSortBtn = new Button("Sort Flights by Price (Arrays.sort)");
        genericSortBtn.getStyleClass().add("primary-btn");
        genericSortBtn.setOnAction(e -> {
            Flight[] sorted = mainController.getFlightController().sortFlights(
                    flightsTable.getItems(), null,
                    "using genericSort(Flight[]) -> Arrays.sort (by total price)");
            flightsTable.setItems(FXCollections.observableArrayList(sorted));
            setActiveSortButton(genericSortBtn);
        });

        Button sortDepartureBtn = new Button("Sort by Departure");
        sortDepartureBtn.getStyleClass().add("secondary-btn");
        sortDepartureBtn.setOnAction(e -> {
            Flight[] sorted = mainController.getFlightController().sortFlights(
                    flightsTable.getItems(),
                    Comparator.comparing(Flight::getDepartureTime),
                    "by departure time using Comparator");
            flightsTable.setItems(FXCollections.observableArrayList(sorted));
            setActiveSortButton(sortDepartureBtn);
        });

        Button sortSeatsBtn = new Button("Sort by Available Seats");
        sortSeatsBtn.getStyleClass().add("secondary-btn");
        sortSeatsBtn.setOnAction(e -> {
            Flight[] sorted = mainController.getFlightController().sortFlights(
                    flightsTable.getItems(),
                    Comparator.comparingInt(Flight::getAvailableSeatCount).reversed(),
                    "by available seats (highest first)");
            flightsTable.setItems(FXCollections.observableArrayList(sorted));
            setActiveSortButton(sortSeatsBtn);
        });

        sortButtons.addAll(List.of(genericSortBtn, sortDepartureBtn, sortSeatsBtn));

        Region sortSpacer = new Region();
        HBox.setHgrow(sortSpacer, Priority.ALWAYS);
        flightCountLabel.getStyleClass().add("filter-count-label");

        sortBar.getChildren().addAll(genericSortBtn, sortDepartureBtn, sortSeatsBtn, sortSpacer, flightCountLabel);

        // Table
        configureFlightsTable();
        VBox.setVgrow(flightsTable, Priority.ALWAYS);

        // Polymorphism Inspector Card
        VBox inspectorCard = new VBox(6);
        inspectorCard.getStyleClass().add("card");
        Label inspectorTitle = new Label("Polymorphism & Interface Inspector (Select any flight row above)");
        inspectorTitle.getStyleClass().add("card-title");

        inspectorArea.setEditable(false);
        inspectorArea.setPrefRowCount(5);
        inspectorArea.getStyleClass().add("inspector-area");
        inspectorArea.setText(FlightsView.DEFAULT_INSPECTOR_TEXT);

        inspectorCard.getChildren().addAll(inspectorTitle, inspectorArea);

        flightsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateInspector(newVal));

        getChildren().addAll(heading, subtitle, filterBar, sortBar, flightsTable, inspectorCard);

        mainController.addRefreshListener(this::refresh);
        refresh();
    }

    private void configureFlightsTable() {
        flightsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label("No flights match the current filter. Clear filters or click + Add Flight.");
        placeholder.getStyleClass().add("empty-placeholder");
        flightsTable.setPlaceholder(placeholder);

        TableColumn<Flight, String> numCol = new TableColumn<>("Flight #");
        numCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getFlightNumber()));

        TableColumn<Flight, String> airlineCol = new TableColumn<>("Airline");
        airlineCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getAirline().getAirlineCode()));

        TableColumn<Flight, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getFlightType()));

        TableColumn<Flight, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getOrigin() + " → " + d.getValue().getDestination()));

        TableColumn<Flight, String> depCol = new TableColumn<>("Departure");
        depCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDepartureTime().format(Flight.DISPLAY_TIME_FORMAT)));

        TableColumn<Flight, String> baseCol = new TableColumn<>("Base ($)");
        baseCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(String.format(Locale.US, "%.2f", d.getValue().getBasePrice())));
        baseCol.getStyleClass().add("num-col");

        TableColumn<Flight, String> taxCol = new TableColumn<>("Taxes/Fees ($)");
        taxCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(String.format(Locale.US, "%.2f", d.getValue().calculateTaxesAndFees())));
        taxCol.getStyleClass().add("num-col");

        TableColumn<Flight, String> totalCol = new TableColumn<>("Total Fare ($)");
        totalCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(String.format(Locale.US, "%.2f", d.getValue().calculatePrice())));
        totalCol.getStyleClass().add("num-col");

        TableColumn<Flight, Integer> bagCol = new TableColumn<>("Bag (kg)");
        bagCol.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getBaggageAllowanceKg()));
        bagCol.getStyleClass().add("num-col");

        TableColumn<Flight, String> seatsCol = new TableColumn<>("Seats Avail.");
        seatsCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getAvailableSeatCount() + " / " + d.getValue().getTotalSeatCount()));
        seatsCol.getStyleClass().add("num-col");

        TableColumn<Flight, String> refCol = new TableColumn<>("Refundable");
        refCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue() instanceof Refundable ? "Yes" : "No"));

        flightsTable.getColumns().addAll(List.of(
                numCol, airlineCol, typeCol, routeCol, depCol, baseCol, taxCol, totalCol, bagCol, seatsCol, refCol));
    }

    private void applyFilter() {
        List<Flight> matches = mainController.getFlightController().searchFlights(
                originFilterField.getText(),
                destFilterField.getText(),
                null,
                typeFilterCombo.getValue());
        flightsTable.setItems(FXCollections.observableArrayList(matches));
        setActiveSortButton(null);
        updateFlightCount(matches.size());
        mainController.setStatusMessage("Filter applied: showing " + matches.size() + " matching flight(s).");
    }

    private void setActiveSortButton(Button active) {
        for (Button btn : sortButtons) {
            btn.getStyleClass().remove("sort-btn-active");
            if (btn == active) {
                btn.getStyleClass().add("sort-btn-active");
            }
        }
    }

    private void updateFlightCount(int shown) {
        int total = mainController.getFlightController().getAllFlights().size();
        flightCountLabel.setText("Showing " + shown + " of " + total + " flights");
    }

    private void updateInspector(Flight flight) {
        if (flight == null) {
            inspectorArea.setText(FlightsView.DEFAULT_INSPECTOR_TEXT);
            return;
        }
        String refundInfo;
        if (flight instanceof Refundable refundable) {
            refundInfo = String.format(Locale.US, "Implements Refundable: YES | Eligible now: %s | Est. Refund: $%.2f%nPolicy: %s",
                    refundable.isRefundEligible() ? "Yes" : "No",
                    refundable.calculateRefundAmount(),
                    refundable.getRefundPolicy());
        } else {
            refundInfo = "Implements Refundable: NO (Charter flights are strictly non-refundable).";
        }

        inspectorArea.setText(String.format(Locale.US,
                "Runtime Class: com.airline.model.%s   |   Status: %s   |   Total Flights Created (static): %d%n" +
                "Price Breakdown: %s%n" +
                "Arrival Time (derived): %s   |   Occupancy (derived): %.1f%% (%d/%d booked)%n" +
                "Special Requirements: %s%n" +
                "%s",
                flight.getClass().getSimpleName(),
                flight.getStatus().getDisplayName(),
                Flight.getTotalFlightsCreated(),
                flight.getPriceBreakdown(),
                flight.getArrivalTime().format(Flight.DISPLAY_TIME_FORMAT),
                flight.getOccupancyRate(),
                flight.getBookedSeatCount(),
                flight.getTotalSeatCount(),
                flight.getSpecialRequirements(),
                refundInfo));
    }

    private void openAddFlightDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (getScene() != null && getScene().getWindow() != null) {
            dialog.initOwner(getScene().getWindow());
        }
        dialog.setTitle("Add New Flight");

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("app-root");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("Domestic", "International", "Charter"));
        typeCombo.setValue("Domestic");

        ComboBox<Airline> airlineCombo = new ComboBox<>(FXCollections.observableArrayList(mainController.getSystem().getAirlines()));
        if (!airlineCombo.getItems().isEmpty()) {
            airlineCombo.setValue(airlineCombo.getItems().get(0));
        }

        TextField flightNumField = new TextField();
        flightNumField.setPromptText("e.g. MS-777");
        TextField originField = new TextField("CAI");
        TextField destField = new TextField("ASW");
        TextField depField = new TextField(LocalDateTime.now().plusDays(12).withHour(10).withMinute(0).format(Flight.DISPLAY_TIME_FORMAT));
        TextField durationField = new TextField("85");
        TextField priceField = new TextField("150");

        // Subclass-specific fields
        TextField extraText1 = new TextField("T3");
        Label extraLabel1 = new Label("Terminal:");
        TextField extraText2 = new TextField("65");
        Label extraLabel2 = new Label("Customs/Charter Fee:");
        CheckBox flag1 = new CheckBox("Visa Required");
        CheckBox flag2 = new CheckBox("Meal / Lounge Included");

        setNodeVisible(extraLabel2, false);
        setNodeVisible(extraText2, false);
        setNodeVisible(flag1, false);
        setNodeVisible(flag2, false);

        typeCombo.setOnAction(e -> {
            String selected = typeCombo.getValue();
            if ("Domestic".equals(selected)) {
                extraLabel1.setText("Terminal:");
                extraText1.setText("T3");
                setNodeVisible(extraLabel1, true);
                setNodeVisible(extraText1, true);
                setNodeVisible(extraLabel2, false);
                setNodeVisible(extraText2, false);
                setNodeVisible(flag1, false);
                setNodeVisible(flag2, false);
            } else if ("International".equals(selected)) {
                setNodeVisible(extraLabel1, false);
                setNodeVisible(extraText1, false);
                extraLabel2.setText("Customs Fee ($):");
                extraText2.setText("65");
                setNodeVisible(extraLabel2, true);
                setNodeVisible(extraText2, true);
                flag1.setText("Visa Required");
                flag2.setText("Meal Service Included");
                setNodeVisible(flag1, true);
                setNodeVisible(flag2, true);
            } else {
                extraLabel1.setText("Charter Operator:");
                extraText1.setText("Sinai Tours");
                setNodeVisible(extraLabel1, true);
                setNodeVisible(extraText1, true);
                extraLabel2.setText("Charter Flat Fee ($):");
                extraText2.setText(String.valueOf(CharterFlight.DEFAULT_CHARTER_FEE));
                setNodeVisible(extraLabel2, true);
                setNodeVisible(extraText2, true);
                setNodeVisible(flag1, false);
                flag2.setText("Private Lounge Included");
                setNodeVisible(flag2, true);
            }
            dialog.sizeToScene();
        });

        int r = 0;
        grid.add(new Label("Flight Type:"), 0, r);
        grid.add(typeCombo, 1, r++);
        grid.add(new Label("Airline:"), 0, r);
        grid.add(airlineCombo, 1, r++);
        grid.add(new Label("Flight Number:"), 0, r);
        grid.add(flightNumField, 1, r++);
        grid.add(new Label("Origin:"), 0, r);
        grid.add(originField, 1, r++);
        grid.add(new Label("Destination:"), 0, r);
        grid.add(destField, 1, r++);
        grid.add(new Label("Departure (yyyy-MM-dd HH:mm):"), 0, r);
        grid.add(depField, 1, r++);
        grid.add(new Label("Duration (minutes):"), 0, r);
        grid.add(durationField, 1, r++);
        grid.add(new Label("Base Price ($):"), 0, r);
        grid.add(priceField, 1, r++);
        grid.add(extraLabel1, 0, r);
        grid.add(extraText1, 1, r++);
        grid.add(extraLabel2, 0, r);
        grid.add(extraText2, 1, r++);
        grid.add(flag1, 0, r);
        grid.add(flag2, 1, r);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-btn");
        cancelBtn.setCancelButton(true);
        cancelBtn.setOnAction(e -> dialog.close());
        Button saveBtn = new Button("Create Flight");
        saveBtn.getStyleClass().add("primary-btn");
        saveBtn.setDefaultButton(true);
        saveBtn.setOnAction(e -> {
            String type = typeCombo.getValue();
            boolean created;
            if ("Domestic".equals(type)) {
                created = mainController.getFlightController().createDomesticFlight(
                        flightNumField.getText(), airlineCombo.getValue(),
                        originField.getText(), destField.getText(),
                        depField.getText(), durationField.getText(),
                        priceField.getText(), extraText1.getText());
            } else if ("International".equals(type)) {
                created = mainController.getFlightController().createInternationalFlight(
                        flightNumField.getText(), airlineCombo.getValue(),
                        originField.getText(), destField.getText(),
                        depField.getText(), durationField.getText(),
                        priceField.getText(), flag1.isSelected(), flag2.isSelected(), extraText2.getText());
            } else {
                created = mainController.getFlightController().createCharterFlight(
                        flightNumField.getText(), airlineCombo.getValue(),
                        originField.getText(), destField.getText(),
                        depField.getText(), durationField.getText(),
                        priceField.getText(), extraText1.getText(), extraText2.getText(), flag2.isSelected());
            }
            if (created) {
                dialog.close();
            }
        });

        buttons.getChildren().addAll(cancelBtn, saveBtn);
        root.getChildren().addAll(grid, buttons);

        Scene scene = new Scene(root);
        URL css = getClass().getResource("/com/airline/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        dialog.setScene(scene);
        dialog.sizeToScene();
        dialog.showAndWait();
    }

    private void setNodeVisible(javafx.scene.Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void refresh() {
        List<Flight> all = mainController.getFlightController().getAllFlights();
        flightsTable.setItems(FXCollections.observableArrayList(all));
        setActiveSortButton(null);
        updateFlightCount(all.size());
    }
}
