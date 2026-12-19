package com.airline.view;

import com.airline.controller.MainController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Root {@link BorderPane} shell providing top header, left navigation sidebar,
 * center view container, and bottom status bar.
 */
public class MainLayout extends BorderPane {
    private final MainController mainController;
    private final Map<String, Node> views;
    private final Map<String, Button> navButtons;

    public MainLayout(MainController mainController) {
        this.mainController = mainController;
        this.views = new LinkedHashMap<>();
        this.navButtons = new LinkedHashMap<>();

        getStyleClass().add("app-root");

        // Construct views
        DashboardView dashboardView = new DashboardView(mainController, this::showView);
        FlightsView flightsView = new FlightsView(mainController);
        BookingView bookingView = new BookingView(mainController);
        ManageBookingsView manageBookingsView = new ManageBookingsView(mainController);
        PassengersAirlinesView passengersAirlinesView = new PassengersAirlinesView(mainController);

        views.put("Dashboard", dashboardView);
        views.put("Flights & Sort", flightsView);
        views.put("Book Seat", bookingView);
        views.put("Bookings & Refunds", manageBookingsView);
        views.put("Passengers & Airlines", passengersAirlinesView);

        setTop(buildHeaderBar());
        setLeft(buildSidebar());
        setBottom(buildStatusBar());

        registerKeyboardShortcuts();
        showView("Dashboard");
    }

    private void registerKeyboardShortcuts() {
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            KeyCode[] keys = {KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4, KeyCode.DIGIT5};
            int index = 0;
            for (String viewName : views.keySet()) {
                if (index >= keys.length) {
                    break;
                }
                final String target = viewName;
                newScene.getAccelerators().put(
                        new KeyCodeCombination(keys[index], KeyCombination.SHORTCUT_DOWN),
                        () -> showView(target));
                index++;
            }
        });
    }

    public void showView(String name) {
        Node view = views.get(name);
        if (view != null) {
            setCenter(view);
            for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
                entry.getValue().getStyleClass().remove("nav-button-active");
                if (entry.getKey().equals(name)) {
                    entry.getValue().getStyleClass().add("nav-button-active");
                }
            }
        }
    }

    public void visitAllViewsForSmokeTest() {
        for (String name : views.keySet()) {
            showView(name);
        }
        showView("Dashboard");
    }

    private HBox buildHeaderBar() {
        HBox header = new HBox(16);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 22, 14, 22));

        VBox titleBox = new VBox(2);
        Label title = new Label("SkyLine Airline Reservation System");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("CSE 331/339 Advanced Computer Programming  •  OOP, Polymorphism, Generic Sort & JavaFX");
        subtitle.getStyleClass().add("header-subtitle");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("Export CSV Reports");
        exportBtn.getStyleClass().add("header-action-btn");
        exportBtn.setOnAction(e -> mainController.getFlightController().exportDataToCsv());

        header.getChildren().addAll(titleBox, spacer, exportBtn);
        return header;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(18, 12, 18, 12));
        sidebar.setPrefWidth(220);

        Label sectionLabel = new Label("NAVIGATION");
        sectionLabel.getStyleClass().add("sidebar-section-label");
        sidebar.getChildren().add(sectionLabel);

        int shortcutNum = 1;
        for (String viewName : views.keySet()) {
            Button btn = new Button(viewName);
            btn.getStyleClass().add("nav-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setTooltip(new Tooltip("Switch to " + viewName + " (Ctrl+" + shortcutNum + ")"));
            btn.setOnAction(e -> showView(viewName));
            navButtons.put(viewName, btn);
            sidebar.getChildren().add(btn);
            shortcutNum++;
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label courseBadge = new Label("JavaFX MVC  •  No Threads");
        courseBadge.getStyleClass().add("sidebar-footer-label");
        sidebar.getChildren().addAll(spacer, courseBadge);
        return sidebar;
    }

    private HBox buildStatusBar() {
        HBox bar = new HBox(10);
        bar.getStyleClass().add("status-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(8, 18, 8, 18));

        Label prefix = new Label("STATUS:");
        prefix.getStyleClass().add("status-prefix");

        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("status-text");
        // Chapter 14 §14.5 Property Binding
        statusLabel.textProperty().bind(mainController.statusMessageProperty());

        bar.getChildren().addAll(prefix, statusLabel);
        return bar;
    }
}
