package com.airline;

import com.airline.exception.AirlineException;
import com.airline.exception.BookingNotFoundException;
import com.airline.exception.FlightFullException;
import com.airline.exception.FlightNotFoundException;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.NonRefundableException;
import com.airline.exception.SeatAlreadyBookedException;
import com.airline.model.Airline;
import com.airline.model.Booking;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.InternationalFlight;
import com.airline.model.Passenger;
import com.airline.model.enums.FlightStatus;
import com.airline.model.enums.LoyaltyTier;
import com.airline.service.ReservationSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionHandlingTest {
    private ReservationSystem system;
    private DomesticFlight smallFlight;
    private InternationalFlight intlFlight;
    private CharterFlight charterFlight;
    private Passenger withPassport;
    private Passenger noPassport;

    @BeforeEach
    void setUp() {
        system = new ReservationSystem();
        Airline egyptAir = new Airline("MS", "EgyptAir", "Egypt");
        LocalDateTime dep = LocalDateTime.now().plusDays(10);

        smallFlight = new DomesticFlight("MS-10", egyptAir, "CAI", "LXR", dep, 60, 100.0, 0, 0, 1, "T1"); // 4 seats
        intlFlight = new InternationalFlight("MS-20", egyptAir, "CAI", "CDG", dep, 270, 450.0, 0, 1, 1, true, true, 70.0);
        charterFlight = new CharterFlight("MS-30", egyptAir, "CAI", "SSH", dep, 65, 180.0, 0, 0, 1, "TourCo", 85.0, false);

        withPassport = new Passenger("Hana Kamal", "P987654", "hana@mail.com", "0100", LoyaltyTier.GOLD);
        noPassport = new Passenger("Omar Tarek", "", "omar@mail.com", "0101", LoyaltyTier.STANDARD);

        system.addFlight(smallFlight);
        system.addFlight(intlFlight);
        system.addFlight(charterFlight);
        system.registerPassenger(withPassport);
        system.registerPassenger(noPassport);
    }

    @Test
    @DisplayName("Double-booking an occupied seat throws SeatAlreadyBookedException")
    void testSeatAlreadyBookedException() throws AirlineException {
        system.createBooking(withPassport.getPassengerId(), "MS-10", "1A");

        SeatAlreadyBookedException ex = assertThrows(SeatAlreadyBookedException.class,
                () -> system.createBooking(noPassport.getPassengerId(), "MS-10", "1A"));
        assertTrue(ex.getMessage().contains("1A"));
        assertEquals("1A", ex.getSeatNumber());
        assertEquals("MS-10", ex.getFlightNumber());
    }

    @Test
    @DisplayName("Booking when every seat is occupied throws FlightFullException")
    void testFlightFullException() throws AirlineException {
        system.createBooking(withPassport.getPassengerId(), "MS-10", "1A");
        system.createBooking(withPassport.getPassengerId(), "MS-10", "1B");
        system.createBooking(withPassport.getPassengerId(), "MS-10", "1C");
        system.createBooking(withPassport.getPassengerId(), "MS-10", "1D");

        FlightFullException ex = assertThrows(FlightFullException.class,
                () -> system.createBooking(noPassport.getPassengerId(), "MS-10", "1A"));
        assertTrue(ex.getMessage().contains("MS-10"));
        assertEquals("MS-10", ex.getFlightNumber());
    }

    @Test
    @DisplayName("Finding or booking an unknown flight throws FlightNotFoundException")
    void testFlightNotFoundException() {
        FlightNotFoundException ex = assertThrows(FlightNotFoundException.class,
                () -> system.createBooking(withPassport.getPassengerId(), "ZZ-999", "1A"));
        assertTrue(ex.getMessage().contains("ZZ-999"));
        assertEquals("ZZ-999", ex.getFlightNumber());
    }

    @Test
    @DisplayName("Cancelling an unknown booking throws BookingNotFoundException")
    void testBookingNotFoundException() {
        BookingNotFoundException ex = assertThrows(BookingNotFoundException.class,
                () -> system.cancelBooking("BK-99999"));
        assertTrue(ex.getMessage().contains("BK-99999"));
        assertEquals("BK-99999", ex.getBookingId());
    }

    @Test
    @DisplayName("Booking an international flight without a passport throws InvalidBookingException")
    void testMissingPassportForInternationalFlight() {
        InvalidBookingException ex = assertThrows(InvalidBookingException.class,
                () -> system.createBooking(noPassport.getPassengerId(), "MS-20", "1A"));
        assertTrue(ex.getMessage().toLowerCase().contains("passport"));
    }

    @Test
    @DisplayName("Cancelling an already cancelled booking, double-refunding, or booking a cancelled flight throws InvalidBookingException")
    void testInvalidBookingScenarios() throws AirlineException {
        Booking booking = system.createBooking(withPassport.getPassengerId(), "MS-10", "1B");
        system.cancelBooking(booking.getBookingId());

        assertThrows(InvalidBookingException.class, () -> system.cancelBooking(booking.getBookingId()));
        assertThrows(InvalidBookingException.class, () -> system.processRefund(booking));

        smallFlight.setStatus(FlightStatus.CANCELLED);
        assertThrows(InvalidBookingException.class,
                () -> system.createBooking(withPassport.getPassengerId(), "MS-10", "1C"));
    }

    @Test
    @DisplayName("Refunding a CharterFlight booking throws NonRefundableException")
    void testNonRefundableExceptionOnCharterBooking() throws AirlineException {
        Booking charterBooking = system.createBooking(withPassport.getPassengerId(), "MS-30", "1A");

        NonRefundableException ex = assertThrows(NonRefundableException.class,
                () -> system.processRefund(charterBooking));
        assertTrue(ex.getMessage().toLowerCase().contains("not eligible"));
    }

    @Test
    @DisplayName("Invalid constructor/setter domain arguments throw IllegalArgumentException")
    void testIllegalArgumentValidations() {
        Airline airline = new Airline("AA", "AirAlpha", "Egypt");
        LocalDateTime dep = LocalDateTime.now().plusDays(3);

        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("AA-1", airline, "CAI", "LXR", dep, 60, -50.0, 0, 0, 1, "T1"));
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("AA-N", airline, "CAI", "LXR", dep, 60, Double.NaN, 0, 0, 1, "T1"));
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("AA-I", airline, "CAI", "LXR", dep, 60, Double.POSITIVE_INFINITY, 0, 0, 1, "T1"));
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("AA-2", airline, "CAI", "CAI", dep, 60, 100.0, 0, 0, 1, "T1"));
        assertThrows(IllegalArgumentException.class,
                () -> new Passenger("", "A123", "valid@mail.com", "010", LoyaltyTier.STANDARD));
        assertThrows(IllegalArgumentException.class,
                () -> new Passenger("Valid Name", "A123", "invalid-email", "010", LoyaltyTier.STANDARD));
        assertThrows(IllegalArgumentException.class,
                () -> new Passenger("Valid Name", "A123", "a@b.", "010", LoyaltyTier.STANDARD));
    }
}
