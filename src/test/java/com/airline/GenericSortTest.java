package com.airline;

import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.service.ReservationSystem;
import com.airline.service.SampleDataSeeder;
import com.airline.service.SortUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericSortTest {
    private ReservationSystem system;

    @BeforeEach
    void setUp() {
        system = new ReservationSystem();
        SampleDataSeeder.seed(system);
    }

    @Test
    @DisplayName("getSortedFlights sorts mixed flight subclasses in ascending polymorphic price order")
    void testGenericSortByTotalPrice() {
        Flight[] sorted = system.getSortedFlights();
        assertEquals(6, sorted.length);

        for (int i = 0; i < sorted.length - 1; i++) {
            assertTrue(sorted[i].calculatePrice() <= sorted[i + 1].calculatePrice(),
                    "Expected " + sorted[i] + " <= " + sorted[i + 1]);
        }
        assertEquals("MS-042", sorted[0].getFlightNumber());
        assertEquals("LH-581", sorted[sorted.length - 1].getFlightNumber());
    }

    @Test
    @DisplayName("compareTo breaks ties by departure time and then flight number")
    void testCompareToTieBreaking() {
        Airline a = new Airline("TS", "TestAir", "Egypt");
        LocalDateTime t1 = LocalDateTime.now().plusDays(5).withSecond(0).withNano(0);
        LocalDateTime t2 = t1.plusHours(3);

        // Same total price ($123.00)
        Flight later = new DomesticFlight("TS-001", a, "CAI", "SSH", t2, 60, 100.0, 0, 0, 1, "T1");
        Flight earlierB = new DomesticFlight("TS-009", a, "CAI", "SSH", t1, 60, 100.0, 0, 0, 1, "T1");
        Flight earlierA = new DomesticFlight("TS-002", a, "CAI", "SSH", t1, 60, 100.0, 0, 0, 1, "T1");

        Flight[] flights = {later, earlierB, earlierA};
        SortUtils.genericSort(flights);

        assertEquals("TS-002", flights[0].getFlightNumber());
        assertEquals("TS-009", flights[1].getFlightNumber());
        assertEquals("TS-001", flights[2].getFlightNumber());
    }

    @Test
    @DisplayName("SortUtils sorts arrays with custom Comparator (departure time)")
    void testSortWithCustomComparator() {
        Flight[] byDeparture = system.getSortedFlights(Comparator.comparing(Flight::getDepartureTime));
        for (int i = 0; i < byDeparture.length - 1; i++) {
            org.junit.jupiter.api.Assertions.assertFalse(
                    byDeparture[i].getDepartureTime().isAfter(byDeparture[i + 1].getDepartureTime()));
        }
    }

    @Test
    @DisplayName("SortUtils works generically on other Comparable types (Strings)")
    void testGenericSortOnStrings() {
        String[] codes = {"LH", "EK", "NC", "MS"};
        SortUtils.genericSort(codes);
        assertEquals("EK", codes[0]);
        assertEquals("LH", codes[1]);
        assertEquals("MS", codes[2]);
        assertEquals("NC", codes[3]);
    }

    @Test
    @DisplayName("SortUtils throws IllegalArgumentException on null array or null comparator")
    void testNullArgumentsThrow() {
        assertThrows(IllegalArgumentException.class, () -> SortUtils.genericSort((Flight[]) null));
        assertThrows(IllegalArgumentException.class, () -> SortUtils.genericSort(new Flight[0], null));
    }

    @Test
    @DisplayName("International, Domestic, and Charter can coexist and sort in a single Flight[]")
    void testHeterogeneousFlightArraySort() {
        Airline a = new Airline("MX", "MixAir", "UAE");
        LocalDateTime dep = LocalDateTime.now().plusDays(12);
        Flight[] mixed = {
                new InternationalFlight("MX-3", a, "CAI", "LHR", dep, 300, 300.0, 0, 0, 1, true, true, 50.0), // 395
                new DomesticFlight("MX-1", a, "CAI", "ASW", dep, 80, 100.0, 0, 0, 1, "T1"),                    // 123
                new CharterFlight("MX-2", a, "CAI", "HRG", dep, 60, 150.0, 0, 0, 1, "Op", 70.0, false)          // 220
        };
        SortUtils.genericSort(mixed);
        assertEquals("MX-1", mixed[0].getFlightNumber());
        assertEquals("MX-2", mixed[1].getFlightNumber());
        assertEquals("MX-3", mixed[2].getFlightNumber());
    }
}
