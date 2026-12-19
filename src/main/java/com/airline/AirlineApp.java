package com.airline;

import com.airline.controller.MainController;
import com.airline.service.ReservationSystem;
import com.airline.service.SampleDataSeeder;
import com.airline.view.MainLayout;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Main JavaFX {@link Application} entry point for the SkyLine Airline Reservation System.
 */
public class AirlineApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        ReservationSystem system = new ReservationSystem();
        SampleDataSeeder.seed(system);

        MainController controller = new MainController(system);
        MainLayout layout = new MainLayout(controller);

        Scene scene = new Scene(layout, 1240, 780);
        URL cssUrl = getClass().getResource("/com/airline/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("SkyLine — Airline Reservation System");
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(680);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Supports headless automated verification (--smoke-test)
        if (getParameters().getRaw().contains("--smoke-test")) {
            layout.visitAllViewsForSmokeTest();
            System.out.println("SMOKE_TEST_OK: All 5 JavaFX views initialized and rendered.");
            Platform.runLater(Platform::exit);
        }
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
