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
        +getFlightCount() int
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
        +DISPLAY_TIME_FORMAT: DateTimeFormatter$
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
        +getTotalSeatCount() int
        +getAvailableSeatCount() int
        +getBookedSeatCount() int
        +getAvailableSeats() List~Seat~
        +getOccupancyRate() double
        +findSeat(seatNumber: String) Seat
        +compareTo(other: Flight) int
    }

    class DomesticFlight {
        +DOMESTIC_TAX_RATE: double$
        +AIRPORT_FACILITY_FEE: double$
        +REFUND_RATE: double$
        +MIN_REFUND_HOURS: int$
        +BAGGAGE_ALLOWANCE_KG: int$
        -domesticTerminal: String
        +DomesticFlight()
        +DomesticFlight(..., terminal: String)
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
        +BAGGAGE_ALLOWANCE_KG: int$
        -visaRequired: boolean
        -mealServiceIncluded: boolean
        -customsFee: double
        +InternationalFlight()
        +InternationalFlight(..., visa, meal, fee)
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
        +BAGGAGE_ALLOWANCE_KG: int$
        -charterOperator: String
        -charterFlatFee: double
        -privateLoungeIncluded: boolean
        +CharterFlight()
        +CharterFlight(..., operator, fee, lounge)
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
        +Passenger()
        +Passenger(name, passport, email, phone, tier)
        +Passenger(passengerId, name, passport, email, phone, tier)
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
        +Booking()
        +Booking(passenger: Passenger, flight: Flight, seat: Seat)
        +Booking(bookingId, passenger, flight, seat, bookingTime)
        +generateNextId()$ String
        +cancel() void
        +markRefunded() void
        +calculatePrice() double
        +getPriceBreakdown() String
        +isRefundEligible() boolean
        +calculateRefundAmount() double
        +getRefundPolicy() String
    }

    class FlightStatus {
        <<enumeration>>
        SCHEDULED
        BOARDING
        DEPARTED
        CANCELLED
        -displayName: String
        +getDisplayName() String
    }

    class SeatClass {
        <<enumeration>>
        ECONOMY
        BUSINESS
        FIRST
        -displayName: String
        -surcharge: double
        +getDisplayName() String
        +getSurcharge() double
    }

    class BookingStatus {
        <<enumeration>>
        CONFIRMED
        CANCELLED
        REFUNDED
        -displayName: String
        +getDisplayName() String
    }

    class LoyaltyTier {
        <<enumeration>>
        STANDARD
        SILVER
        GOLD
        PLATINUM
        -displayName: String
        -discountRate: double
        +getDisplayName() String
        +getDiscountRate() double
    }

    class SortUtils {
        <<utility>>
        -SortUtils()
        +genericSort~T extends Comparable~T~~(array: T[])$ void
        +genericSort~T~(array: T[], comparator: Comparator~? super T~)$ void
    }

    class DataPersistence {
        <<utility>>
        -DataPersistence()
        +exportBookingsCsv(bookings: List~Booking~, outputPath: Path)$ void
        +exportFlightsCsv(flights: List~Flight~, outputPath: Path)$ void
    }

    class ReservationSystem {
        -airlines: List~Airline~
        -flights: List~Flight~
        -passengers: List~Passenger~
        -bookings: List~Booking~
        +ReservationSystem()
        +getAirlines() List~Airline~
        +getFlights() List~Flight~
        +getPassengers() List~Passenger~
        +getBookings() List~Booking~
        +addAirline(airline: Airline) void
        +findAirlineByCode(code: String) Airline
        +addFlight(flight: Flight) void
        +findFlightByNumber(flightNumber: String) Flight
        +registerPassenger(passenger: Passenger) void
        +findPassengerById(passengerId: String) Passenger
        +findBookingById(bookingId: String) Booking
        +getSortedFlights() Flight[]
        +getSortedFlights(comparator: Comparator~Flight~) Flight[]
        +searchFlights(origin, destination, airlineCode, flightType) List~Flight~
        +createBooking(passengerId, flightNumber, seatNumber) Booking
        +cancelBooking(bookingId: String) void
        +processRefund(item: Refundable) double
        +getActiveBookingCount() int
        +calculateTotalRevenue() double
        +calculateTotalPrice(items: Priceable[]) double
    }

    class Exception {
        <<exception>>
    }
    class AirlineException {
        <<exception>>
        +AirlineException(message: String)
        +AirlineException(message: String, cause: Throwable)
    }
    class SeatAlreadyBookedException {
        <<exception>>
        -seatNumber: String
        -flightNumber: String
        +getSeatNumber() String
        +getFlightNumber() String
    }
    class FlightFullException {
        <<exception>>
        -flightNumber: String
        +getFlightNumber() String
    }
    class BookingNotFoundException {
        <<exception>>
        -bookingId: String
        +getBookingId() String
    }
    class FlightNotFoundException {
        <<exception>>
        -flightNumber: String
        +getFlightNumber() String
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
    Seat ..> SeatAlreadyBookedException : throws
    Booking ..> InvalidBookingException : throws
    Booking ..> NonRefundableException : throws

    AirlineException --|> Exception
    SeatAlreadyBookedException --|> AirlineException
    FlightFullException --|> AirlineException
    BookingNotFoundException --|> AirlineException
    FlightNotFoundException --|> AirlineException
    InvalidBookingException --|> AirlineException
    NonRefundableException --|> AirlineException
```
