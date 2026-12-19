package com.airline.service;

import com.airline.exception.BookingNotFoundException;
import com.airline.exception.FlightFullException;
import com.airline.exception.FlightNotFoundException;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.NonRefundableException;
import com.airline.exception.SeatAlreadyBookedException;
import com.airline.model.Airline;
import com.airline.model.Booking;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.model.Passenger;
import com.airline.model.Priceable;
import com.airline.model.Refundable;
import com.airline.model.Seat;
import com.airline.model.enums.BookingStatus;
import com.airline.model.enums.FlightStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Core service facade managing airlines, flights, passengers, bookings, sorting, and refunds.
 * Analogous to the {@code LibraryManager} pattern shown in the project specification.
 */
public class ReservationSystem {
    // ── Instance Data Fields ──────────────────────────────────────────────
    private final List<Airline> airlines;
    private final List<Flight> flights;
    private final List<Passenger> passengers;
    private final List<Booking> bookings;

    // ── Constructors ──────────────────────────────────────────────────────
    public ReservationSystem() {
        this.airlines = new ArrayList<>();
        this.flights = new ArrayList<>();
        this.passengers = new ArrayList<>();
        this.bookings = new ArrayList<>();
    }

    // ── Collection Accessors (Unmodifiable Views) ─────────────────────────
    public List<Airline> getAirlines() {
        return Collections.unmodifiableList(airlines);
    }

    public List<Flight> getFlights() {
        return Collections.unmodifiableList(flights);
    }

    public List<Passenger> getPassengers() {
        return Collections.unmodifiableList(passengers);
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    // ── Airline Management ────────────────────────────────────────────────
    public void addAirline(Airline airline) {
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null.");
        }
        if (findAirlineByCode(airline.getAirlineCode()) != null) {
            throw new IllegalArgumentException(
                    "Airline with code '" + airline.getAirlineCode() + "' already exists.");
        }
        airlines.add(airline);
    }

    public Airline findAirlineByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String target = code.trim();
        for (Airline airline : airlines) {
            if (airline.getAirlineCode().equalsIgnoreCase(target)) {
                return airline;
            }
        }
        return null;
    }

    // ── Flight Management ─────────────────────────────────────────────────
    public void addFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null.");
        }
        if (containsFlightNumber(flight.getFlightNumber())) {
            throw new IllegalArgumentException(
                    "Flight '" + flight.getFlightNumber() + "' is already registered.");
        }
        Airline airline = flight.getAirline();
        Airline existingAirline = findAirlineByCode(airline.getAirlineCode());
        if (existingAirline != null && existingAirline != airline) {
            throw new IllegalArgumentException(
                    "Airline code '" + airline.getAirlineCode()
                            + "' is already registered with a different Airline instance.");
        }
        if (airline.findFlightByNumber(flight.getFlightNumber()) == null) {
            airline.addFlight(flight);
        }
        if (existingAirline == null) {
            airlines.add(airline);
        }
        flights.add(flight);
    }

    public Flight findFlightByNumber(String flightNumber) throws FlightNotFoundException {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new FlightNotFoundException(String.valueOf(flightNumber));
        }
        String target = flightNumber.trim();
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(target)) {
                return flight;
            }
        }
        throw new FlightNotFoundException(flightNumber);
    }

    private boolean containsFlightNumber(String flightNumber) {
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return true;
            }
        }
        return false;
    }

    // ── Generic Sort Methods (Bold Entity: Flights) ───────────────────────
    /**
     * Sorts all flights using their natural {@link Comparable} order (total polymorphic price,
     * then departure time, then flight number) via {@link SortUtils#genericSort(Comparable[])}.
     */
    public Flight[] getSortedFlights() {
        Flight[] flightArray = flights.toArray(new Flight[0]);
        SortUtils.genericSort(flightArray);
        return flightArray;
    }

    /**
     * Sorts all flights using a custom {@link Comparator} via
     * {@link SortUtils#genericSort(Object[], Comparator)}.
     */
    public Flight[] getSortedFlights(Comparator<Flight> comparator) {
        Flight[] flightArray = flights.toArray(new Flight[0]);
        SortUtils.genericSort(flightArray, comparator);
        return flightArray;
    }

    /**
     * Searches flights matching optional origin, destination, airline code, and flight type filters.
     */
    public List<Flight> searchFlights(String origin, String destination, String airlineCode, String flightType) {
        List<Flight> matches = new ArrayList<>();
        String originFilter = normalizeFilter(origin);
        String destFilter = normalizeFilter(destination);
        String airlineFilter = normalizeFilter(airlineCode);
        String typeFilter = normalizeFilter(flightType);

        for (Flight flight : flights) {
            boolean okOrigin = originFilter.isEmpty() || flight.getOrigin().toLowerCase(Locale.ROOT).contains(originFilter);
            boolean okDest = destFilter.isEmpty() || flight.getDestination().toLowerCase(Locale.ROOT).contains(destFilter);
            boolean okAirline = airlineFilter.isEmpty()
                    || flight.getAirline().getAirlineCode().toLowerCase(Locale.ROOT).equals(airlineFilter);
            boolean okType = typeFilter.isEmpty() || typeFilter.equals("all")
                    || flight.getFlightType().toLowerCase(Locale.ROOT).equals(typeFilter);

            if (okOrigin && okDest && okAirline && okType) {
                matches.add(flight);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    private String normalizeFilter(String value) {
        return (value == null) ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    // ── Passenger Management ──────────────────────────────────────────────
    public void registerPassenger(Passenger passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger cannot be null.");
        }
        if (findPassengerById(passenger.getPassengerId()) != null) {
            throw new IllegalArgumentException(
                    "Passenger with ID '" + passenger.getPassengerId() + "' already exists.");
        }
        for (Passenger existing : passengers) {
            if (existing.getEmail().equalsIgnoreCase(passenger.getEmail())) {
                throw new IllegalArgumentException(
                        "Passenger with email '" + passenger.getEmail() + "' is already registered.");
            }
        }
        passengers.add(passenger);
    }

    public Passenger findPassengerById(String passengerId) {
        if (passengerId == null || passengerId.isBlank()) {
            return null;
        }
        String target = passengerId.trim();
        for (Passenger passenger : passengers) {
            if (passenger.getPassengerId().equalsIgnoreCase(target)) {
                return passenger;
            }
        }
        return null;
    }

    // ── Booking & Refund Workflows ────────────────────────────────────────
    public Booking findBookingById(String bookingId) throws BookingNotFoundException {
        if (bookingId == null || bookingId.isBlank()) {
            throw new BookingNotFoundException(String.valueOf(bookingId));
        }
        String target = bookingId.trim();
        for (Booking booking : bookings) {
            if (booking.getBookingId().equalsIgnoreCase(target)) {
                return booking;
            }
        }
        throw new BookingNotFoundException(bookingId);
    }

    /**
     * Creates a booking after enforcing flight status, capacity, passport, and seat checks.
     */
    public Booking createBooking(String passengerId, String flightNumber, String seatNumber)
            throws FlightNotFoundException, SeatAlreadyBookedException, FlightFullException, InvalidBookingException {
        Passenger passenger = findPassengerById(passengerId);
        if (passenger == null) {
            throw new InvalidBookingException("Passenger '" + passengerId + "' is not registered.");
        }
        Flight flight = findFlightByNumber(flightNumber);
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new InvalidBookingException(
                    "Flight " + flight.getFlightNumber() + " is not open for booking (status: "
                            + flight.getStatus().getDisplayName() + ").");
        }
        if (flight.getAvailableSeatCount() == 0) {
            throw new FlightFullException(flight.getFlightNumber());
        }
        if (flight instanceof InternationalFlight && !passenger.hasPassport()) {
            throw new InvalidBookingException(
                    "Passport number is required for international flights (" + flight.getFlightNumber() + ").");
        }
        Seat seat = flight.findSeat(seatNumber);
        if (seat == null) {
            throw new InvalidBookingException(
                    "Seat '" + seatNumber + "' does not exist on flight " + flight.getFlightNumber() + ".");
        }

        // Reserves seat or throws SeatAlreadyBookedException
        seat.reserve(flight.getFlightNumber());

        Booking booking = new Booking(passenger, flight, seat);
        bookings.add(booking);
        passenger.addBooking(booking);
        return booking;
    }

    /**
     * Cancels a booking by ID and releases its seat back to the flight.
     */
    public void cancelBooking(String bookingId) throws BookingNotFoundException, InvalidBookingException {
        Booking booking = findBookingById(bookingId);
        booking.cancel();
    }

    /**
     * Polymorphically processes a refund for any {@link Refundable} object.
     * Mirrors the {@code sellItem(Sellable)} interface usage pattern from the project specification.
     */
    public double processRefund(Refundable item) throws NonRefundableException, InvalidBookingException {
        if (item == null) {
            throw new IllegalArgumentException("Refundable item cannot be null.");
        }
        if (item instanceof Booking booking) {
            double refundAmount = booking.calculateRefundAmount();
            booking.markRefunded();
            return refundAmount;
        }
        if (!item.isRefundEligible()) {
            throw new NonRefundableException(
                    "Item is not eligible for refund. " + item.getRefundPolicy());
        }
        return item.calculateRefundAmount();
    }

    // ── Financial & Polymorphic Helpers ───────────────────────────────────
    public int getActiveBookingCount() {
        int count = 0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CONFIRMED) {
                count++;
            }
        }
        return count;
    }

    /**
     * Computes confirmed revenue using the {@link Priceable} interface contract.
     */
    public double calculateTotalRevenue() {
        double total = 0.0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CONFIRMED) {
                total += booking.calculatePrice();
            }
        }
        return total;
    }

    /**
     * Demonstrates polymorphism across unrelated classes implementing {@link Priceable}.
     */
    public double calculateTotalPrice(Priceable[] items) {
        if (items == null) {
            throw new IllegalArgumentException("Items array cannot be null.");
        }
        double total = 0.0;
        for (Priceable item : items) {
            if (item != null) {
                total += item.calculatePrice();
            }
        }
        return total;
    }
}
