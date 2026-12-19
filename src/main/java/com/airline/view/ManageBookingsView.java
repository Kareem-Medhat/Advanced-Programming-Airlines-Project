package com.airline.view;

import com.airline.controller.MainController;
import com.airline.model.Booking;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Displays all bookings and allows cancelling bookings or processing refunds via
 * the polymorphic {@code Refundable} interface (catching {@code NonRefundableException} on Charter bookings).
 */
public class ManageBookingsView extends VBox {
    private final MainController mainController;
    private final TableView<Booking> bookingsTable;
    private final TextArea detailArea;

    public ManageBookingsView(MainController mainController) {
        this.mainController = mainController;
        this.bookingsTable = new TableView<>();
        this.detailArea = new TextArea();

        setSpacing(14);
        setPadding(new Insets(22));
        getStyleClass().add("view-container");

        Label heading = new Label("Manage Bookings & Refunds");
        heading.getStyleClass().add("view-title");

        Label subtitle = new Label("Cancel bookings to release seats, or invoke ReservationSystem.processRefund(Refundable). Try refunding a Charter booking to see NonRefundableException.");
        subtitle.getStyleClass().add("view-subtitle");

        // Action Bar
        HBox actionBar = new HBox(10);
        actionBar.getStyleClass().add("toolbar-card");
        actionBar.setAlignment(Pos.CENTER_LEFT);

        Button cancelBtn = new Button("Cancel Booking");
        cancelBtn.getStyleClass().add("secondary-btn");
        cancelBtn.disableProperty().bind(bookingsTable.getSelectionModel().selectedItemProperty().isNull());
        cancelBtn.setOnAction(e -> {
            Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Cancellation");
            confirm.setHeaderText("Cancel booking " + selected.getBookingId() + "?");
            confirm.setContentText("Passenger " + selected.getPassenger().getFullName()
                    + " will lose seat " + selected.getSeat().getSeatNumber()
                    + " on flight " + selected.getFlight().getFlightNumber() + ".");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                mainController.getBookingController().cancelBooking(selected.getBookingId());
            }
        });

        Button refundBtn = new Button("Process Refund (Refundable)");
        refundBtn.getStyleClass().add("primary-btn");
        refundBtn.disableProperty().bind(bookingsTable.getSelectionModel().selectedItemProperty().isNull());
        refundBtn.setOnAction(e -> {
            Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
            mainController.getBookingController().refundBooking(selected);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("Export CSV Reports");
        exportBtn.getStyleClass().add("secondary-btn");
        exportBtn.setOnAction(e -> mainController.getFlightController().exportDataToCsv());

        actionBar.getChildren().addAll(cancelBtn, refundBtn, spacer, exportBtn);

        configureTable();
        VBox.setVgrow(bookingsTable, Priority.ALWAYS);

        // Detail Card
        VBox detailCard = new VBox(6);
        detailCard.getStyleClass().add("card");
        Label detailTitle = new Label("Booking Price Breakdown & Refund Policy");
        detailTitle.getStyleClass().add("card-title");

        detailArea.setEditable(false);
        detailArea.setPrefRowCount(6);
        detailArea.getStyleClass().add("inspector-area");
        detailArea.setText("Select a booking row to inspect its itemized Priceable breakdown and Refundable policy.");

        detailCard.getChildren().addAll(detailTitle, detailArea);

        bookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> updateDetail(newV));

        getChildren().addAll(heading, subtitle, actionBar, bookingsTable, detailCard);

        mainController.addRefreshListener(this::refresh);
        refresh();
    }

    private void configureTable() {
        bookingsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label("No bookings recorded yet. Book a seat from the Book Seat view.");
        placeholder.getStyleClass().add("empty-placeholder");
        bookingsTable.setPlaceholder(placeholder);

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getBookingId()));

        TableColumn<Booking, String> passCol = new TableColumn<>("Passenger");
        passCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getPassenger().getFullName()));

        TableColumn<Booking, String> flightCol = new TableColumn<>("Flight #");
        flightCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getFlight().getFlightNumber()));

        TableColumn<Booking, String> typeCol = new TableColumn<>("Flight Type");
        typeCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getFlight().getFlightType()));

        TableColumn<Booking, String> seatCol = new TableColumn<>("Seat");
        seatCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSeat().getSeatNumber()));

        TableColumn<Booking, String> classCol = new TableColumn<>("Class");
        classCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSeat().getSeatClass().getDisplayName()));

        TableColumn<Booking, String> priceCol = new TableColumn<>("Total ($)");
        priceCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(String.format(java.util.Locale.US, "%.2f", d.getValue().calculatePrice())));
        priceCol.getStyleClass().add("num-col");

        TableColumn<Booking, String> eligibleCol = new TableColumn<>("Refundable?");
        eligibleCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().isRefundEligible() ? "Yes" : "No"));

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getStatus().getDisplayName()));

        bookingsTable.getColumns().addAll(java.util.List.of(idCol, passCol, flightCol, typeCol, seatCol, classCol, priceCol, eligibleCol, statusCol));
    }

    private void updateDetail(Booking booking) {
        if (booking == null) {
            detailArea.setText("Select a booking row to inspect its itemized Priceable breakdown and Refundable policy.");
            return;
        }
        detailArea.setText(String.format(java.util.Locale.US,
                "%s%n%nRefund Eligible: %s   |   Estimated Refund Amount: $%.2f%nPolicy: %s",
                booking.getPriceBreakdown(),
                booking.isRefundEligible() ? "YES" : "NO",
                booking.calculateRefundAmount(),
                booking.getRefundPolicy()));
    }

    private void refresh() {
        Booking prev = bookingsTable.getSelectionModel().getSelectedItem();
        bookingsTable.setItems(FXCollections.observableArrayList(mainController.getSystem().getBookings()));
        if (prev != null) {
            bookingsTable.getSelectionModel().select(prev);
        }
        updateDetail(bookingsTable.getSelectionModel().getSelectedItem());
    }
}
