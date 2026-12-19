# UML Class Diagram — SkyLine Airline Reservation System

This Mermaid diagram mirrors [`UML_Class_Diagram.puml`](UML_Class_Diagram.puml) and follows Chapter 13 UML notation (abstract classes, interfaces, inheritance, realization, composition, aggregation, and multiplicities).

```mermaid
classDiagram
    class Priceable {
        <<interface>>
        +calculatePrice()* double
        +getPriceBreakdown()* String
    }

    class Refundable {
        <<interface>>
        +isRefundEligible()* boolean
        +calculateRefundAmount()* double
        +getRefundPolicy()* String
    }

    class Comparable~Flight~ {
        <<interface>>
        +compareTo(o: Flight)* int
    }

    class Airline {
        -airlineCode: String
        -name: String
        -country: String
        -flights: List~Flight~
        +Airline()
        +Airline(airlineCode, name, country)
        +addFlight(flight: Flight) void
        +removeFlight(flightNumber: String) boolean
        +findFlightByNumber(flightNumber: String) Flight
        +getFlights() List~Flight~
    }

    class Seat {
        +WINDOW_SEAT_FEE: double$
        -seatNumber: String
        -seatClass: SeatClass
        -windowSeat: boolean
        -booked: boolean
        +Seat()
        +Seat(seatNumber, seatClass, windowSeat)
        +reserve(flightNumber: String) void
        +release() void
        +calculatePrice() double
        +getPriceBreakdown() String
    }

    class Flight {
        <<abstract>>
        -totalFlightsCreated: int$
        -flightNumber: String
        -airline: Airline
        -origin: String
        -destination: String
        -departureTime: LocalDateTime
        -durationMinutes: int
        -basePrice: double
        -seats: List~Seat~
        -status: FlightStatus
        #Flight()
        #Flight(...)
        +getTotalFlightsCreated()$ int
        +getFlightType()* String
        +calculateTaxesAndFees()* double
        +getBaggageAllowanceKg()* int
        +getSpecialRequirements()* String
        +calculatePrice() double
        +getPriceBreakdown() String
        +getArrivalTime() LocalDateTime
        +getAvailableSeatCount() int
        +getOccupancyRate() double
        +compareTo(other: Flight) int
    }

    class DomesticFlight {
        +DOMESTIC_TAX_RATE: double$
        +AIRPORT_FACILITY_FEE: double$
        +REFUND_RATE: double$
        +MIN_REFUND_HOURS: int$
        -domesticTerminal: String
        +getFlightType() String
        +calculateTaxesAndFees() double
        +getBaggageAllowanceKg() int
        +getSpecialRequirements() String
        +isRefundEligible() boolean
        +calculateRefundAmount() double
        +getRefundPolicy() String
    }

    class InternationalFlight {
        +INTERNATIONAL_TAX_RATE: double$
        +DEFAULT_CUSTOMS_FEE: double$
        +REFUND_RATE: double$
        +MIN_REFUND_HOURS: int$
        -visaRequired: boolean
        -mealServiceIncluded: boolean
        -customsFee: double
        +getFlightType() String
        +calculateTaxesAndFees() double
        +getBaggageAllowanceKg() int
        +getSpecialRequirements() String
        +isRefundEligible() boolean
        +calculateRefundAmount() double
        +getRefundPolicy() String
    }

    class CharterFlight {
        +DEFAULT_CHARTER_FEE: double$
        -charterOperator: String
        -charterFlatFee: double
        -privateLoungeIncluded: boolean
        +getFlightType() String
        +calculateTaxesAndFees() double
        +getBaggageAllowanceKg() int
        +getSpecialRequirements() String
    }

    class Passenger {
        -nextPassengerSeq: int$
        -passengerId: String
        -fullName: String
        -passportNumber: String
        -email: String
        -phone: String
        -loyaltyTier: LoyaltyTier
        -bookings: List~Booking~
        +generateNextId()$ String
        +getDiscountRate() double
        +hasPassport() boolean
        +addBooking(booking: Booking) void
    }

    class Booking {
        -nextBookingSeq: int$
        -bookingId: String
        -passenger: Passenger
        -flight: Flight
        -seat: Seat
        -bookingTime: LocalDateTime
        -status: BookingStatus
        +generateNextId()$ String
        +cancel() void
        +markRefunded() void
        +calculatePrice() double
        +getPriceBreakdown() String
        +isRefundEligible() boolean
        +calculateRefundAmount() double
        +getRefundPolicy() String
    }

    class SortUtils {
        <<utility>>
        +genericSort(array: T[])$ void
        +genericSort(array: T[], comparator)$ void
    }

    class ReservationSystem {
        -airlines: List~Airline~
        -flights: List~Flight~
        -passengers: List~Passenger~
        -bookings: List~Booking~
        +addAirline(airline: Airline) void
        +addFlight(flight: Flight) void
        +findFlightByNumber(flightNumber: String) Flight
        +getSortedFlights() Flight[]
        +createBooking(passengerId, flightNumber, seatNumber) Booking
        +cancelBooking(bookingId: String) void
        +processRefund(item: Refundable) double
        +calculateTotalRevenue() double
        +calculateTotalPrice(items: Priceable[]) double
    }

    class AirlineException {
        <<exception>>
    }
    class SeatAlreadyBookedException {
        <<exception>>
    }
    class FlightFullException {
        <<exception>>
    }
    class BookingNotFoundException {
        <<exception>>
    }
    class FlightNotFoundException {
        <<exception>>
    }
    class InvalidBookingException {
        <<exception>>
    }
    class NonRefundableException {
        <<exception>>
    }

    Flight ..|> Comparable~Flight~
    Flight ..|> Priceable
    DomesticFlight ..|> Refundable
    InternationalFlight ..|> Refundable
    Seat ..|> Priceable
    Booking ..|> Priceable
    Booking ..|> Refundable

    DomesticFlight --|> Flight
    InternationalFlight --|> Flight
    CharterFlight --|> Flight

    Flight "1" *-- "1..*" Seat : owns
    Airline "1" o-- "0..*" Flight : operates
    ReservationSystem "1" o-- "0..*" Airline : manages
    ReservationSystem "1" o-- "0..*" Flight : schedules
    ReservationSystem "1" o-- "0..*" Passenger : registers
    ReservationSystem "1" o-- "0..*" Booking : records
    Passenger "1" -- "0..*" Booking : holds
    Booking "0..*" --> "1" Flight : for
    Booking "0..*" --> "1" Seat : reserves
    ReservationSystem ..> SortUtils : uses
    ReservationSystem ..> AirlineException : throws

    SeatAlreadyBookedException --|> AirlineException
    FlightFullException --|> AirlineException
    BookingNotFoundException --|> AirlineException
    FlightNotFoundException --|> AirlineException
    InvalidBookingException --|> AirlineException
    NonRefundableException --|> AirlineException
```
