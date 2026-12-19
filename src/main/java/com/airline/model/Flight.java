package com.airline.model;

import com.airline.model.enums.FlightStatus;
import com.airline.model.enums.SeatClass;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Abstract superclass representing any scheduled flight in the reservation system.
 * Models a strong "is-a" hierarchy extended by {@link DomesticFlight},
 * {@link InternationalFlight}, and {@link CharterFlight}.
 *
 * <p>Follows Chapter 13 guidelines:
 * <ul>
 *   <li>Encapsulated private fields with getters/setters only where appropriate.</li>
 *   <li>No redundant derived data fields (arrival time, seat counts, occupancy rate are computed).</li>
 *   <li>Static counter managed via static accessor, never passed via constructors.</li>
 * </ul>
 */
public abstract class Flight implements Comparable<Flight>, Priceable {
    // ── Static Constants & Fields ─────────────────────────────────────────
    public static final DateTimeFormatter DISPLAY_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String[] SEAT_LETTERS = {"A", "B", "C", "D"};
    private static int totalFlightsCreated = 0;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private final String flightNumber;
    private Airline airline;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private int durationMinutes;
    private double basePrice;
    private final List<Seat> seats;
    private FlightStatus status;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Protected no-arg constructor for subclasses.
     */
    protected Flight() {
        this("XX-000", new Airline(), "CAI", "SSH",
                LocalDateTime.now().plusDays(7), 60, 100.0, 1, 1, 2);
    }

    /**
     * Protected parameterized constructor invoked via {@code super(...)} by concrete subclasses.
     */
    protected Flight(String flightNumber,
                     Airline airline,
                     String origin,
                     String destination,
                     LocalDateTime departureTime,
                     int durationMinutes,
                     double basePrice,
                     int firstRows,
                     int businessRows,
                     int economyRows) {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number cannot be null or blank.");
        }
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null.");
        }
        if (origin == null || origin.isBlank()) {
            throw new IllegalArgumentException("Origin airport cannot be null or blank.");
        }
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Destination airport cannot be null or blank.");
        }
        if (origin.trim().equalsIgnoreCase(destination.trim())) {
            throw new IllegalArgumentException("Origin and destination cannot be identical.");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be null.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Flight duration must be positive.");
        }
        if (!Double.isFinite(basePrice) || basePrice < 0) {
            throw new IllegalArgumentException("Base price must be a finite non-negative number.");
        }
        if (firstRows < 0 || businessRows < 0 || economyRows < 0
                || ((long) firstRows + businessRows + economyRows) == 0L) {
            throw new IllegalArgumentException("Flight must have at least one seat row.");
        }

        this.flightNumber = flightNumber.trim().toUpperCase(Locale.ROOT);
        this.airline = airline;
        this.origin = origin.trim().toUpperCase(Locale.ROOT);
        this.destination = destination.trim().toUpperCase(Locale.ROOT);
        this.departureTime = departureTime;
        this.durationMinutes = durationMinutes;
        this.basePrice = (basePrice == 0.0) ? 0.0 : basePrice;
        this.seats = new ArrayList<>();
        this.status = FlightStatus.SCHEDULED;

        initializeSeats(firstRows, businessRows, economyRows);
        Flight.totalFlightsCreated++;
    }

    // ── Static Accessors ──────────────────────────────────────────────────
    public static int getTotalFlightsCreated() {
        return Flight.totalFlightsCreated;
    }

    // ── Abstract Methods (Polymorphic Contract) ───────────────────────────
    public abstract String getFlightType();

    public abstract double calculateTaxesAndFees();

    public abstract int getBaggageAllowanceKg();

    public abstract String getSpecialRequirements();

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getFlightNumber() {
        return flightNumber;
    }

    public Airline getAirline() {
        return airline;
    }

    public void setAirline(Airline airline) {
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null.");
        }
        this.airline = airline;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        if (origin == null || origin.isBlank()) {
            throw new IllegalArgumentException("Origin airport cannot be null or blank.");
        }
        String normalized = origin.trim().toUpperCase(Locale.ROOT);
        if (normalized.equalsIgnoreCase(this.destination)) {
            throw new IllegalArgumentException("Origin and destination cannot be identical.");
        }
        this.origin = normalized;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Destination airport cannot be null or blank.");
        }
        String normalized = destination.trim().toUpperCase(Locale.ROOT);
        if (normalized.equalsIgnoreCase(this.origin)) {
            throw new IllegalArgumentException("Origin and destination cannot be identical.");
        }
        this.destination = normalized;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be null.");
        }
        this.departureTime = departureTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Flight duration must be positive.");
        }
        this.durationMinutes = durationMinutes;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (!Double.isFinite(basePrice) || basePrice < 0) {
            throw new IllegalArgumentException("Base price must be a finite non-negative number.");
        }
        this.basePrice = (basePrice == 0.0) ? 0.0 : basePrice;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Flight status cannot be null.");
        }
        this.status = status;
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    // ── Derived & Seat Methods (No Redundant Fields) ──────────────────────
    public LocalDateTime getArrivalTime() {
        return departureTime.plusMinutes(durationMinutes);
    }

    public int getTotalSeatCount() {
        return seats.size();
    }

    public int getAvailableSeatCount() {
        int available = 0;
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                available++;
            }
        }
        return available;
    }

    public int getBookedSeatCount() {
        return getTotalSeatCount() - getAvailableSeatCount();
    }

    public double getOccupancyRate() {
        if (seats.isEmpty()) {
            return 0.0;
        }
        return (getBookedSeatCount() * 100.0) / getTotalSeatCount();
    }

    public List<Seat> getAvailableSeats() {
        List<Seat> available = new ArrayList<>();
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                available.add(seat);
            }
        }
        return Collections.unmodifiableList(available);
    }

    /**
     * Finds a seat on this flight by seat number, or null if it does not exist.
     */
    public Seat findSeat(String seatNumber) {
        if (seatNumber == null || seatNumber.isBlank()) {
            return null;
        }
        String target = seatNumber.trim();
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(target)) {
                return seat;
            }
        }
        return null;
    }

    private void initializeSeats(int firstRows, int businessRows, int economyRows) {
        int currentRow = 1;
        currentRow = addCabinRows(currentRow, firstRows, SeatClass.FIRST);
        currentRow = addCabinRows(currentRow, businessRows, SeatClass.BUSINESS);
        addCabinRows(currentRow, economyRows, SeatClass.ECONOMY);
    }

    private int addCabinRows(int startRow, int rowCount, SeatClass seatClass) {
        int row = startRow;
        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < Flight.SEAT_LETTERS.length; j++) {
                boolean isWindow = (j == 0 || j == Flight.SEAT_LETTERS.length - 1);
                String seatNumber = row + Flight.SEAT_LETTERS[j];
                seats.add(new Seat(seatNumber, seatClass, isWindow));
            }
            row++;
        }
        return row;
    }

    // ── Priceable Implementation (Template Method + Dynamic Binding) ──────
    @Override
    public double calculatePrice() {
        return basePrice + calculateTaxesAndFees();
    }

    @Override
    public String getPriceBreakdown() {
        return String.format(Locale.US, "%s Flight %s (%s -> %s): Base $%.2f + Taxes/Fees $%.2f = Total $%.2f",
                getFlightType(), flightNumber, origin, destination,
                basePrice, calculateTaxesAndFees(), calculatePrice());
    }

    // ── Comparable<Flight> Implementation ─────────────────────────────────
    @Override
    public int compareTo(Flight other) {
        int priceCompare = Double.compare(this.calculatePrice(), other.calculatePrice());
        if (priceCompare != 0) {
            return priceCompare;
        }
        int timeCompare = this.departureTime.compareTo(other.departureTime);
        if (timeCompare != 0) {
            return timeCompare;
        }
        return this.flightNumber.compareTo(other.flightNumber);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s [%s] %s -> %s ($%.2f)",
                flightNumber, getFlightType(), origin, destination, calculatePrice());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Flight other)) {
            return false;
        }
        return flightNumber.equalsIgnoreCase(other.flightNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightNumber.toUpperCase(Locale.ROOT));
    }
}
