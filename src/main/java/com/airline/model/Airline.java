package com.airline.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Represents an airline carrier operating flights in the reservation system.
 */
public class Airline {
    // ── Instance Data Fields ──────────────────────────────────────────────
    private final String airlineCode;
    private String name;
    private String country;
    private final List<Flight> flights;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default Airline instance.
     */
    public Airline() {
        this("UNK", "Unknown Airline", "Unknown");
    }

    /**
     * Constructs an Airline with validated code, name, and country.
     */
    public Airline(String airlineCode, String name, String country) {
        if (airlineCode == null || airlineCode.isBlank()) {
            throw new IllegalArgumentException("Airline code cannot be null or blank.");
        }
        this.airlineCode = airlineCode.trim().toUpperCase(Locale.ROOT);
        this.flights = new ArrayList<>();
        setName(name);
        setCountry(country);
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getAirlineCode() {
        return airlineCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Airline name cannot be null or blank.");
        }
        this.name = name.trim();
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Airline country cannot be null or blank.");
        }
        this.country = country.trim();
    }

    /**
     * Returns an unmodifiable view of this airline's fleet flights.
     */
    public List<Flight> getFlights() {
        return Collections.unmodifiableList(flights);
    }

    // ── Derived & Domain Methods ──────────────────────────────────────────
    public int getFlightCount() {
        return flights.size();
    }

    /**
     * Adds a flight to this airline's schedule if it is not already registered.
     */
    public void addFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null.");
        }
        if (!this.equals(flight.getAirline())) {
            throw new IllegalArgumentException(
                    "Flight " + flight.getFlightNumber() + " belongs to airline "
                            + flight.getAirline().getAirlineCode() + ", not " + airlineCode + ".");
        }
        if (findFlightByNumber(flight.getFlightNumber()) != null) {
            throw new IllegalArgumentException(
                    "Flight " + flight.getFlightNumber() + " already belongs to airline " + airlineCode + ".");
        }
        flights.add(flight);
    }

    /**
     * Removes a flight from this airline by its flight number.
     *
     * @return true if removed, false if not found
     */
    public boolean removeFlight(String flightNumber) {
        if (flightNumber == null || flightNumber.isBlank()) {
            return false;
        }
        return flights.removeIf(f -> f.getFlightNumber().equalsIgnoreCase(flightNumber.trim()));
    }

    /**
     * Finds a flight operated by this airline by flight number, or null if absent.
     */
    public Flight findFlightByNumber(String flightNumber) {
        if (flightNumber == null || flightNumber.isBlank()) {
            return null;
        }
        String target = flightNumber.trim();
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(target)) {
                return flight;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name + " (" + airlineCode + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Airline other)) {
            return false;
        }
        return airlineCode.equalsIgnoreCase(other.airlineCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(airlineCode.toUpperCase(Locale.ROOT));
    }
}
