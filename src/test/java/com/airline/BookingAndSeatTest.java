package com.airline;

import com.airline.exception.AirlineException;
import com.airline.model.Airline;
import com.airline.model.Booking;
import com.airline.model.DomesticFlight;
import com.airline.model.Passenger;
import com.airline.model.Priceable;
import com.airline.model.Seat;
import com.airline.model.enums.BookingStatus;
import com.airline.model.enums.LoyaltyTier;
import com.airline.model.enums.SeatClass;
import com.airline.service.ReservationSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingAndSeatTest {
    private ReservationSystem system;
    private DomesticFlight flight;
    private Passenger standardPassenger;
    private Passenger platinumPassenger;

    @BeforeEach
    void setUp() {
        system = new ReservationSystem();
        Airline airline = new Airline("MS", "EgyptAir", "Egypt");
        flight = new DomesticFlight("MS-200", airline, "CAI", "SSH",
                LocalDateTime.now().plusDays(7), 65, 100.0, 1, 1, 1, "T3");
        standardPassenger = new Passenger("Ali Standard", "A111111", "ali@mail.com", "0100", LoyaltyTier.STANDARD);
        platinumPassenger = new Passenger("Mona Platinum", "B222222", "mona@mail.com", "0101", LoyaltyTier.PLATINUM);

        system.addFlight(flight);
        system.registerPassenger(standardPassenger);
        system.registerPassenger(platinumPassenger);
    }

    @Test
    @DisplayName("Seat surcharge includes cabin class surcharge and window fee")
    void testSeatPriceCalculation() {
        Seat firstWindow = flight.findSeat("1A");
        Seat firstAisle = flight.findSeat("1B");
        Seat economyAisle = flight.findSeat("3B");

        assertAll("Seat Priceable calculations",
                () -> assertEquals(SeatClass.FIRST.getSurcharge() + Seat.WINDOW_SEAT_FEE, firstWindow.calculatePrice(), 0.001),
                () -> assertEquals(SeatClass.FIRST.getSurcharge(), firstAisle.calculatePrice(), 0.001),
                () -> assertEquals(0.0, economyAisle.calculatePrice(), 0.001)
        );
    }

    @Test
    @DisplayName("Booking price applies passenger loyalty discount accurately")
    void testLoyaltyDiscountAppliedToBooking() throws AirlineException {
        Booking bStandard = system.createBooking(standardPassenger.getPassengerId(), "MS-200", "2B");
        Booking bPlatinum = system.createBooking(platinumPassenger.getPassengerId(), "MS-200", "2A");

        // Flight total = 100 + 8 + 15 = 123.0; 2B (Business aisle) = 120.0 -> 243.0
        assertEquals(243.0, bStandard.calculatePrice(), 0.001);
        // 2A (Business window) = 135.0 -> subtotal 258.0 * 0.85 = 219.30
        assertEquals(258.0 * 0.85, bPlatinum.calculatePrice(), 0.001);
        assertEquals(243.0 + (258.0 * 0.85), system.calculateTotalRevenue(), 0.001);
    }

    @Test
    @DisplayName("Priceable interface sums prices across unrelated classes (Flight, Seat, Booking)")
    void testCrossClassPriceablePolymorphism() throws AirlineException {
        Booking booking = system.createBooking(standardPassenger.getPassengerId(), "MS-200", "3B");
        Seat extraSeat = new Seat("1A", SeatClass.FIRST, true);

        Priceable[] items = {flight, extraSeat, booking};
        double expected = flight.calculatePrice() + extraSeat.calculatePrice() + booking.calculatePrice();
        assertEquals(expected, system.calculateTotalPrice(items), 0.001);
    }

    @Test
    @DisplayName("Cancelling a booking frees the seat and allows re-booking")
    void testCancelBookingReleasesSeat() throws AirlineException {
        Booking booking = system.createBooking(standardPassenger.getPassengerId(), "MS-200", "3A");
        assertTrue(flight.findSeat("3A").isBooked());

        system.cancelBooking(booking.getBookingId());

        assertAll("Post-cancellation state",
                () -> assertEquals(BookingStatus.CANCELLED, booking.getStatus()),
                () -> assertFalse(flight.findSeat("3A").isBooked()),
                () -> assertEquals(0.0, system.calculateTotalRevenue(), 0.001)
        );

        Booking rebooked = system.createBooking(platinumPassenger.getPassengerId(), "MS-200", "3A");
        assertEquals(BookingStatus.CONFIRMED, rebooked.getStatus());
        assertTrue(flight.findSeat("3A").isBooked());
    }

    @Test
    @DisplayName("processRefund refunds eligible domestic booking and releases seat")
    void testProcessRefundOnDomesticBooking() throws AirlineException {
        Booking booking = system.createBooking(standardPassenger.getPassengerId(), "MS-200", "3B");
        double expectedRefund = booking.calculatePrice() * DomesticFlight.REFUND_RATE;

        double actualRefund = system.processRefund(booking);

        assertAll("Post-refund state",
                () -> assertEquals(expectedRefund, actualRefund, 0.001),
                () -> assertEquals(BookingStatus.REFUNDED, booking.getStatus()),
                () -> assertFalse(flight.findSeat("3B").isBooked()),
                () -> assertEquals(0, system.getActiveBookingCount()),
                () -> assertEquals(0.0, system.calculateTotalRevenue(), 0.001)
        );

        org.junit.jupiter.api.Assertions.assertThrows(
                com.airline.exception.InvalidBookingException.class,
                () -> system.processRefund(booking));
    }
}
