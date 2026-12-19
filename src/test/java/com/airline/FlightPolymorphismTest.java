package com.airline;

import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.model.Refundable;
import com.airline.model.enums.FlightStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightPolymorphismTest {
    private DomesticFlight domestic;
    private InternationalFlight international;
    private CharterFlight charter;
    private LocalDateTime baseTime;

    @BeforeEach
    void setUp() {
        Airline egyptAir = new Airline("MS", "EgyptAir", "Egypt");
        Airline emirates = new Airline("EK", "Emirates", "UAE");
        Airline nileCharter = new Airline("NC", "Nile Charter", "Egypt");
        baseTime = LocalDateTime.now().plusDays(10).withSecond(0).withNano(0);

        domestic = new DomesticFlight("MS-101", egyptAir, "CAI", "LXR",
                baseTime, 70, 100.0, 1, 1, 2, "T2");
        international = new InternationalFlight("EK-202", emirates, "CAI", "DXB",
                baseTime.plusHours(2), 210, 400.0, 1, 1, 2, true, true, 65.0);
        charter = new CharterFlight("NC-303", nileCharter, "CAI", "HRG",
                baseTime.plusHours(4), 75, 200.0, 0, 1, 2, "Red Sea Tours", 95.0, true);
    }

    @Test
    @DisplayName("Polymorphic Flight references dispatch calculatePrice, taxes, and baggage accurately")
    void testPolymorphicFlightCalculations() {
        Flight[] fleet = {domestic, international, charter};

        assertAll("Polymorphic flight behaviors",
                () -> assertEquals("Domestic", fleet[0].getFlightType()),
                () -> assertEquals(23.0, fleet[0].calculateTaxesAndFees(), 0.001),
                () -> assertEquals(123.0, fleet[0].calculatePrice(), 0.001),
                () -> assertEquals(20, fleet[0].getBaggageAllowanceKg()),

                () -> assertEquals("International", fleet[1].getFlightType()),
                () -> assertEquals(125.0, fleet[1].calculateTaxesAndFees(), 0.001),
                () -> assertEquals(525.0, fleet[1].calculatePrice(), 0.001),
                () -> assertEquals(30, fleet[1].getBaggageAllowanceKg()),

                () -> assertEquals("Charter", fleet[2].getFlightType()),
                () -> assertEquals(95.0, fleet[2].calculateTaxesAndFees(), 0.001),
                () -> assertEquals(295.0, fleet[2].calculatePrice(), 0.001),
                () -> assertEquals(25, fleet[2].getBaggageAllowanceKg())
        );
    }

    @Test
    @DisplayName("Special requirements and price breakdown reflect concrete subclass details")
    void testSpecialRequirementsAndBreakdown() {
        assertAll("Subclass-specific descriptions",
                () -> assertTrue(domestic.getSpecialRequirements().contains("Terminal T2")),
                () -> assertTrue(international.getSpecialRequirements().contains("Entry visa required")),
                () -> assertTrue(international.getSpecialRequirements().contains("In-flight meal included")),
                () -> assertTrue(charter.getSpecialRequirements().contains("NON-REFUNDABLE")),
                () -> assertTrue(domestic.getPriceBreakdown().contains("123.00"))
        );
    }

    @Test
    @DisplayName("Derived properties compute arrival time, seat counts, and occupancy dynamically")
    void testDerivedProperties() throws com.airline.exception.SeatAlreadyBookedException {
        assertEquals(baseTime.plusMinutes(70), domestic.getArrivalTime());
        assertEquals(16, domestic.getTotalSeatCount());
        assertEquals(16, domestic.getAvailableSeatCount());
        assertEquals(0, domestic.getBookedSeatCount());
        assertEquals(0.0, domestic.getOccupancyRate(), 0.001);

        domestic.getSeats().get(0).reserve("MS-101");
        assertEquals(15, domestic.getAvailableSeatCount());
        assertEquals(1, domestic.getBookedSeatCount());
        assertTrue(domestic.getOccupancyRate() > 0.0);
        domestic.getSeats().get(0).release();
        assertEquals(16, domestic.getAvailableSeatCount());
        assertEquals(0, domestic.getBookedSeatCount());
    }

    @Test
    @DisplayName("Domestic and International implement Refundable; Charter intentionally does not")
    void testRefundableInterfaceAdoption() {
        assertAll("Refundable interface check",
                () -> assertTrue(domestic instanceof Refundable),
                () -> assertTrue(international instanceof Refundable),
                () -> assertFalse(charter instanceof Refundable),
                () -> assertTrue(domestic.isRefundEligible()),
                () -> assertEquals(123.0 * 0.85, domestic.calculateRefundAmount(), 0.001),
                () -> assertTrue(international.isRefundEligible()),
                () -> assertEquals(525.0 * 0.75, international.calculateRefundAmount(), 0.001)
        );
    }

    @Test
    @DisplayName("Flight becomes ineligible for refund if cancelled or within minimum hours window")
    void testRefundIneligibleWhenCancelledOrTooClose() {
        domestic.setStatus(FlightStatus.CANCELLED);
        assertFalse(domestic.isRefundEligible());
        assertEquals(0.0, domestic.calculateRefundAmount(), 0.001);

        InternationalFlight departingSoon = new InternationalFlight(
                "EK-999", international.getAirline(), "CAI", "DXB",
                LocalDateTime.now().plusHours(12), 200, 300.0, 0, 1, 1, false, true, 50.0);
        assertFalse(departingSoon.isRefundEligible());
        assertEquals(0.0, departingSoon.calculateRefundAmount(), 0.001);
    }

    @Test
    @DisplayName("Static flight counter increments whenever flights are constructed")
    void testStaticFlightCounter() {
        int before = Flight.getTotalFlightsCreated();
        new DomesticFlight();
        assertEquals(before + 1, Flight.getTotalFlightsCreated());
    }
}
