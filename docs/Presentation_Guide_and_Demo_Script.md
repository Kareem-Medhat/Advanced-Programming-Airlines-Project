# Presentation Guide & Live Demo Script (15 Minutes)

**Project:** SkyLine Airline Reservation System  
**Course:** CSE 331 / CSE 339 — Advanced Computer Programming (Fall 2026)  
**Target Score:** 10/10 Core + 2/2 Bonus (JUnit 5 + Perfect Presentation) = **12/10**

> Replace the `[Team Member N]` placeholders below once your group roster is finalized.  
> **Companion Slide Deck (14 slides, 16:9):** [`docs/SkyLine_Presentation.pdf`](SkyLine_Presentation.pdf) (LMS-ready) & [`docs/SkyLine_Presentation.pptx`](SkyLine_Presentation.pptx) (editable, with speaker notes) — slides map directly to Sections 1–7 (`Slides 2–4` §1, `Slides 5–7` §2, `Slide 8` §3, `Slide 9` §4, `Slides 10–11` §5, `Slide 12` §6, `Slide 13` Bonus JUnit, `Slide 14` §7).

---

## Team Roles & Contributions (Template)

| Member | Suggested Role | Primary Packages / Deliverables |
|---|---|---|
| `[Team Member 1]` | Team Lead & Core Architecture | `Flight`, `DomesticFlight`, `InternationalFlight`, `CharterFlight`, UML Diagrams |
| `[Team Member 2]` | Domain Entities & Interfaces | `Airline`, `Seat`, `Passenger`, `Booking`, `Priceable`, `Refundable`, `enums` |
| `[Team Member 3]` | Services, Sorting & Exceptions | `ReservationSystem`, `SortUtils`, `DataPersistence`, `exception/*`, `SampleDataSeeder` |
| `[Team Member 4]` | JavaFX GUI & Styling | `controller/*`, `view/*`, `styles.css`, `AirlineApp`, `Launcher` |
| `[Team Member 5]` | Testing, QA & Documentation | `src/test/java/com/airline/*` (33 JUnit 5 tests), Presentation Slides, Live Demo Lead |

*(For a 3- or 4-person team, merge Testing + Docs into Lead/Domain or Services roles.)*

---

## Strict 15-Minute Agenda

Follow the exact order mandated by `Presentation_guidelines_and_mark_scheme_2026.pdf`:

### 1. System Overview + UML Class Diagram (3 minutes)
- Open `docs/UML_Class_Diagram.png` (covers core `model`, `model.enums`, `service`, and `exception` layers; walk through `controller` and `view` directly in code).
- Explain the layered MVC architecture: `model` + `exception` → `service` → `controller` → `view` (JavaFX).
- Highlight key UML notation from Chapter 13:
  - Italicized abstract class (`Flight`) and abstract methods (`getFlightType`, `calculateTaxesAndFees`, `getBaggageAllowanceKg`, `getSpecialRequirements`).
  - `<<interface>>` stereotypes (`Priceable`, `Refundable`, `Comparable<Flight>`) with dashed hollow realization arrows.
  - Solid hollow inheritance arrows (`DomesticFlight`, `InternationalFlight`, `CharterFlight` → `Flight`).
  - Filled diamond composition (`Flight 1 *── 1..* Seat`: seats live and die with their flight).
  - Hollow diamond aggregation (`Airline 1 ◇── 0..* Flight`, `ReservationSystem` managing collections).
- Present the Team Roles table above (30 seconds).

### 2. OOP Concepts Demonstration (3 minutes)
- **Encapsulation**: Show `Flight.java` and `Passenger.java` — all fields are `private`; immutable IDs (`flightNumber`, `airlineCode`, `passengerId`, `bookingId`) have getters only; collections return `Collections.unmodifiableList(...)`; required-field setters validate invariants while optional strings (`passportNumber`, `phone`) normalize `null` to `""`.
- **No Derived Fields & Proper Static Usage** (Ch. 13 Slides 51–54): Point to `Flight.getArrivalTime()`, `Flight.getAvailableSeatCount()`, `Flight.getOccupancyRate()`, and `Flight.totalFlightsCreated` (accessed via `Flight.getTotalFlightsCreated()`, never set in a constructor parameter).
- **Abstract Class vs. Interfaces** (Ch. 13 Slides 39–43):
  - `Flight` models a strong *"is-a"* hierarchy with shared state (`origin`, `destination`, `basePrice`, `seats`) and `protected` constructors.
  - `Priceable` enforces common behavior across **unrelated** classes (`Flight`, `Seat`, `Booking`).
  - `Refundable` models an optional capability — implemented by `DomesticFlight`, `InternationalFlight`, and `Booking`, intentionally **omitted** by `CharterFlight`.
- **Polymorphism**: Show `ReservationSystem.processRefund(Refundable item)` and `ReservationSystem.calculateTotalPrice(Priceable[] items)`, plus `Flight.calculatePrice()` dynamically dispatching `calculateTaxesAndFees()`.

### 3. Generic Sort Demonstration (1 minute)
- Show `SortUtils.java` (`genericSort(T[] array)` calling `java.util.Arrays.sort(array)` — directly matching Ch. 13 Slide 30).
- Show `Flight.compareTo(Flight other)` (compares polymorphic `calculatePrice()`, then ties broken by `departureTime` and `flightNumber`).
- Show `ReservationSystem.getSortedFlights()` converting flights to `Flight[]` and calling `SortUtils.genericSort(flightArray)`.
- Mention that the live demo will click **"Sort Flights by Price (Arrays.sort)"** to visibly reorder the mixed subclasses.

### 4. Exception Handling (1 minute)
- Show the custom checked exception hierarchy under `src/main/java/com/airline/exception/`: `AirlineException` → `SeatAlreadyBookedException`, `FlightFullException`, `BookingNotFoundException`, `FlightNotFoundException`, `InvalidBookingException`, `NonRefundableException`.
- Show `BookingController.java` — domain/service methods **detect** and `throw` exceptions; controller **catches** each specific type in `try / catch / finally`, shows a clear JavaFX `Alert`, updates the status bar (including when `refundBooking(null)` reports no selection), and keeps the GUI alive.
- Note that simple null checks use `if` statements (not `try/catch`), matching Chapter 12 Slides 69–70.

### 5. GUI Walkthrough (2 minutes)
- Explain the MVC connection:
  - `MainLayout` (`BorderPane`) swaps 5 views (`DashboardView`, `FlightsView`, `BookingView`, `ManageBookingsView`, `PassengersAirlinesView`).
  - `DashboardView` KPI labels and bottom status bar use **JavaFX Property Binding** (`.textProperty().bind(...)` from Lecture 07 §14.5).
  - Lambda event handlers delegate to controllers (`FlightController`, `BookingController`, `PassengerAirlineController`), keeping UI code free of business logic.

### 6. Live Demo Script (3 minutes)
Run via `mvn javafx:run` (or `Launcher.main` in IDE):

1. **Dashboard (20 sec)**: Point out the 5 live-bound KPI cards (`4 Airlines`, `6 Flights`, `5 Passengers`, `3 Active Bookings`, Revenue) and Airline fleet summary table.
2. **Flights & Generic Sort (45 sec)**:
   - Open **Flights & Sort** — note flights are initially **unsorted** (`EK-924`, `MS-060`, `LH-581`, `NC-401`, `MS-042`, `NC-409`).
   - Click a `DomesticFlight`, an `InternationalFlight`, and a `CharterFlight` to show the **Polymorphism & Interface Inspector** updating runtime class, tax calculation, baggage allowance, and `Refundable` status.
   - Click **Sort Flights by Price (Arrays.sort)** → flights snap into ascending total-fare order (`MS-042` cheapest → `LH-581` most expensive).
3. **Interactive Seat Map & Exceptions (55 sec)**:
   - Open **Book Seat**. Select flight **`MS-060`** and click an available seat (`2B` → `2B ✓`) → show the live `Priceable` breakdown (flight fare + seat surcharge − loyalty discount) → click **Confirm Booking (Seat 2B)**.
   - Click the red booked seat **`2A ×`** (or click **Test SeatAlreadyBookedException**) → caught error dialog displays `SeatAlreadyBookedException` without crashing!
   - Switch Flight to **`EK-924`** (International) and Passenger to **`Omar Tarek`** (no passport) → click an available seat → **Confirm Booking** → caught warning dialog displays `InvalidBookingException: Passport number is required for international flights (EK-924).`.
4. **Bookings & Polymorphic Refunds (45 sec)**:
   - Open **Bookings & Refunds**.
   - Select the **Charter** booking (`NC-401`, Nadia Mansour) → click **Process Refund (Refundable)** → caught `NonRefundableException` alert!
   - Select the **Domestic** booking (`MS-060`, Salma Hassan) → click **Process Refund (Refundable)** → succeeds, shows exact 85% refund amount, changes status to `Refunded`, releases seat, and updates Dashboard KPIs.
5. **Export & Bonus Verification Mention (15 sec)**: Click **Export CSV Reports** (header or Bookings view, `IOException`-safe) and briefly mention the **33 passing JUnit 5 tests** across 5 test classes (`@BeforeEach`, `@DisplayName`, `@RepeatedTest`, `assertAll`, `assertThrows`, `@TempDir`).

### 7. Q&A + Individual Roles (2 minutes)
Each team member states what they implemented in 1 sentence and answers at least one question.

---

## Extensibility & Viva Q&A Cheat Sheet

1. **"How would you add a new flight type (e.g., `ConnectingFlight` or `CargoFlight`)?"**
   - Add **one new class** extending `Flight` (and optionally `implements Refundable`), implementing its 4 abstract methods (`getFlightType`, `calculateTaxesAndFees`, `getBaggageAllowanceKg`, `getSpecialRequirements`).
   - **Zero changes** are needed in `Airline`, `Booking`, `ReservationSystem`, `SortUtils`, `BookingView`, or `ManageBookingsView`.
2. **"How would you add another billable/refundable product (e.g., `TravelInsurance` or `LoungePass`)?"**
   - Implement `Priceable` and/or `Refundable`. `ReservationSystem.calculateTotalPrice(Priceable[])` and `ReservationSystem.processRefund(Refundable)` work immediately with the new class.
3. **"Why is `Flight` an abstract class while `Refundable` and `Priceable` are interfaces?"**
   - `DomesticFlight`, `InternationalFlight`, and `CharterFlight` share state and a strong *"is-a"* parent-child relationship → abstract class.
   - `Priceable` applies across **unrelated** classes (`Flight`, `Seat`, `Booking`), and `Refundable` is an optional capability not shared by `CharterFlight` → interfaces (Ch. 13 Slides 39–43).
4. **"Why don't you store `totalPrice` in `Booking` or `arrivalTime` / `availableSeatCount` in `Flight`?"**
   - Per Chapter 13 Slide 51 (*Clarity*), derived values must not be stored as redundant fields because they can go out of sync when base price, loyalty tier, departure time, or seat state changes.
5. **"How did you test exception handling automatically?"**
   - In `ExceptionHandlingTest.java`, JUnit 5's `assertThrows(ExpectedException.class, () -> ...)` verifies each expected exception type thrown, along with key exception getters and descriptive messages where checked.
