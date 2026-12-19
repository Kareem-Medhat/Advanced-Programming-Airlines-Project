package com.airline.service;

import com.airline.model.Booking;
import com.airline.model.Flight;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Handles CSV export of flights and bookings, demonstrating checked {@link IOException}
 * propagation and try-with-resources resource management.
 */
public final class DataPersistence {
    private DataPersistence() {
        // Utility class
    }

    /**
     * Exports a list of bookings to a CSV file at {@code outputPath}.
     */
    public static void exportBookingsCsv(List<Booking> bookings, Path outputPath) throws IOException {
        if (bookings == null) {
            throw new IllegalArgumentException("Bookings list cannot be null.");
        }
        if (outputPath == null) {
            throw new IllegalArgumentException("Output path cannot be null.");
        }
        for (Booking b : bookings) {
            if (b == null) {
                throw new IllegalArgumentException("Bookings list cannot contain null entries.");
            }
        }
        ensureParentDirectory(outputPath);

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write("BookingID,PassengerID,PassengerName,FlightNumber,FlightType,Seat,SeatClass,TotalPrice,Status,BookingTime");
            writer.newLine();
            for (Booking b : bookings) {
                writer.write(String.join(",",
                        csv(b.getBookingId()),
                        csv(b.getPassenger().getPassengerId()),
                        csv(b.getPassenger().getFullName()),
                        csv(b.getFlight().getFlightNumber()),
                        csv(b.getFlight().getFlightType()),
                        csv(b.getSeat().getSeatNumber()),
                        csv(b.getSeat().getSeatClass().getDisplayName()),
                        String.format(Locale.US, "%.2f", b.calculatePrice()),
                        csv(b.getStatus().getDisplayName()),
                        csv(b.getBookingTime().format(Flight.DISPLAY_TIME_FORMAT))
                ));
                writer.newLine();
            }
        }
    }

    /**
     * Exports a list of flights to a CSV file at {@code outputPath}.
     */
    public static void exportFlightsCsv(List<Flight> flights, Path outputPath) throws IOException {
        if (flights == null) {
            throw new IllegalArgumentException("Flights list cannot be null.");
        }
        if (outputPath == null) {
            throw new IllegalArgumentException("Output path cannot be null.");
        }
        for (Flight f : flights) {
            if (f == null) {
                throw new IllegalArgumentException("Flights list cannot contain null entries.");
            }
        }
        ensureParentDirectory(outputPath);

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write("FlightNumber,Airline,Type,Origin,Destination,Departure,Arrival,BasePrice,TaxesFees,TotalPrice,BaggageKg,AvailableSeats,Status");
            writer.newLine();
            for (Flight f : flights) {
                writer.write(String.join(",",
                        csv(f.getFlightNumber()),
                        csv(f.getAirline().getAirlineCode()),
                        csv(f.getFlightType()),
                        csv(f.getOrigin()),
                        csv(f.getDestination()),
                        csv(f.getDepartureTime().format(Flight.DISPLAY_TIME_FORMAT)),
                        csv(f.getArrivalTime().format(Flight.DISPLAY_TIME_FORMAT)),
                        String.format(Locale.US, "%.2f", f.getBasePrice()),
                        String.format(Locale.US, "%.2f", f.calculateTaxesAndFees()),
                        String.format(Locale.US, "%.2f", f.calculatePrice()),
                        String.valueOf(f.getBaggageAllowanceKg()),
                        String.valueOf(f.getAvailableSeatCount()),
                        csv(f.getStatus().getDisplayName())
                ));
                writer.newLine();
            }
        }
    }

    private static void ensureParentDirectory(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
