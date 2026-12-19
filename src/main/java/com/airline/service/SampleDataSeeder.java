package com.airline.service;

import com.airline.exception.AirlineException;
import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.InternationalFlight;
import com.airline.model.Passenger;
import com.airline.model.enums.LoyaltyTier;

import java.time.LocalDateTime;

/**
 * Seeds the reservation system with a realistic, unsorted demo dataset ready for live presentation.
 * Departure times are calculated relative to {@link LocalDateTime#now()} so refund windows
 * remain valid whenever the application is launched.
 */
public final class SampleDataSeeder {
    private SampleDataSeeder() {
        // Utility class
    }

    public static void seed(ReservationSystem system) {
        if (system == null) {
            throw new IllegalArgumentException("ReservationSystem cannot be null.");
        }

        // Airlines
        Airline egyptAir = new Airline("MS", "EgyptAir", "Egypt");
        Airline emirates = new Airline("EK", "Emirates", "UAE");
        Airline lufthansa = new Airline("LH", "Lufthansa", "Germany");
        Airline nileCharter = new Airline("NC", "Nile Charter", "Egypt");

        system.addAirline(egyptAir);
        system.addAirline(emirates);
        system.addAirline(lufthansa);
        system.addAirline(nileCharter);

        LocalDateTime base = LocalDateTime.now().withSecond(0).withNano(0);

        // Flights intentionally added in UNSORTED total-price order to highlight generic sorting
        InternationalFlight ek924 = new InternationalFlight(
                "EK-924", emirates, "CAI", "DXB",
                base.plusDays(10).withHour(14).withMinute(30), 210, 380.0,
                1, 1, 2, false, true, 65.0);

        DomesticFlight ms060 = new DomesticFlight(
                "MS-060", egyptAir, "CAI", "SSH",
                base.plusDays(6).withHour(9).withMinute(15), 65, 95.0,
                1, 1, 2, "T3");

        InternationalFlight lh581 = new InternationalFlight(
                "LH-581", lufthansa, "CAI", "FRA",
                base.plusDays(14).withHour(6).withMinute(45), 265, 520.0,
                1, 2, 2, true, true, 85.0);

        CharterFlight nc401 = new CharterFlight(
                "NC-401", nileCharter, "CAI", "HRG",
                base.plusDays(8).withHour(11).withMinute(0), 75, 210.0,
                1, 1, 2, "Red Sea Tours", 95.0, true);

        DomesticFlight ms042 = new DomesticFlight(
                "MS-042", egyptAir, "CAI", "LXR",
                base.plusDays(5).withHour(7).withMinute(0), 70, 75.0,
                1, 1, 2, "T2");

        CharterFlight nc409 = new CharterFlight(
                "NC-409", nileCharter, "ALY", "SSH",
                base.plusDays(9).withHour(16).withMinute(20), 80, 160.0,
                0, 1, 3, "Sinai Wings", 80.0, false);

        system.addFlight(ek924);
        system.addFlight(ms060);
        system.addFlight(lh581);
        system.addFlight(nc401);
        system.addFlight(ms042);
        system.addFlight(nc409);

        // Passengers (Omar Tarek intentionally has no passport for InternationalFlight exception demo)
        Passenger p1 = new Passenger("Salma Hassan", "A12345678", "salma.hassan@mail.com", "+20-100-111-2233", LoyaltyTier.GOLD);
        Passenger p2 = new Passenger("Youssef Adel", "B87654321", "youssef.adel@mail.com", "+20-101-222-3344", LoyaltyTier.PLATINUM);
        Passenger p3 = new Passenger("Omar Tarek", "", "omar.tarek@mail.com", "+20-102-333-4455", LoyaltyTier.STANDARD);
        Passenger p4 = new Passenger("Nadia Mansour", "C55443322", "nadia.mansour@mail.com", "+20-109-444-5566", LoyaltyTier.SILVER);
        Passenger p5 = new Passenger("Karim Nabil", "D99887766", "karim.nabil@mail.com", "+20-111-555-6677", LoyaltyTier.GOLD);

        system.registerPassenger(p1);
        system.registerPassenger(p2);
        system.registerPassenger(p3);
        system.registerPassenger(p4);
        system.registerPassenger(p5);

        // Sample initial bookings (Domestic, International, and non-refundable Charter)
        try {
            system.createBooking(p1.getPassengerId(), "MS-060", "2A");
            system.createBooking(p2.getPassengerId(), "EK-924", "1A");
            system.createBooking(p4.getPassengerId(), "NC-401", "2D");
        } catch (AirlineException ex) {
            throw new IllegalStateException("Failed to seed initial sample bookings: " + ex.getMessage(), ex);
        }
    }
}
