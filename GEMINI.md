# SkyLine Airline Reservation System — Project Context

Authoritative context for Antigravity conversations in `Kareem-Medhat/Advanced-Programming-Airlines-Project`.

## Project Overview & Current Status
- **Course:** CSE 331 / CSE 339 — Advanced Computer Programming (Fall 2026)
- **Application:** SkyLine — JavaFX Airline Reservation System (`Java 17` bytecode target, `OpenJFX 21.0.5`, `JUnit 5.11.4`, Apache Maven `3.9+`, optional Nix dev shell via `flake.nix`).
- **Status (commit `0cc7071` on `main`):** All **10 core + 2 bonus rubric items** are implemented, swarm-audited (487 temporary edge-case tests executed & removed, all bugs/warnings fixed), UI-polished (`ee43c54`), and documented with UML diagrams and a 14-slide presentation deck.
  - **JUnit 5 Suite:** `33 / 33` passing (`0` failures, `0` errors, `0` skipped) across 5 test classes.
  - **Compiler Hygiene:** `0` errors and `0` `[unchecked]` warnings under `javac --release 17 -Xlint:unchecked`.
  - **Headless GUI Smoke Test:** Passing (`SMOKE_TEST_OK: All 5 JavaFX views initialized and rendered.`).
  - **Presentation Deck:** 14-slide 16:9 widescreen deck in `docs/SkyLine_Presentation.pdf` (LMS-ready) and `docs/SkyLine_Presentation.pptx` (editable, with speaker notes), embedding live screenshots captured from `ee43c54`.

## Architecture & Key Paths
```text
src/main/java/com/airline/
├── Launcher.java                # IDE-friendly non-Application entry point
├── AirlineApp.java              # JavaFX Application subclass (supports --smoke-test)
├── model/
│   ├── Priceable.java           # <<interface>> cross-cutting pricing (Flight, Seat, Booking)
│   ├── Refundable.java          # <<interface>> selective refunds (Domestic/Intl/Booking; NOT Charter)
│   ├── Airline.java             # Carrier metadata + fleet aggregation
│   ├── Flight.java              # abstract superclass implements Comparable<Flight>, Priceable
│   ├── DomesticFlight.java      # extends Flight implements Refundable (8% + $15, 20 kg, 85% >24h)
│   ├── InternationalFlight.java # extends Flight implements Refundable (15% + customs, 30 kg, 75% >48h)
│   ├── CharterFlight.java       # extends Flight (flat fee, 25 kg, deliberately NON-REFUNDABLE)
│   ├── Seat.java                # implements Priceable (4/row A-D, A&D window +$15; Flight ◆-- Seat)
│   ├── Passenger.java           # Regex email validation, optional passport, LoyaltyTier
│   ├── Booking.java             # implements Priceable, Refundable
│   └── enums/                   # FlightStatus, SeatClass, BookingStatus, LoyaltyTier
├── exception/                   # Checked AirlineException + 6 domain subclasses
├── service/                     # ReservationSystem, SortUtils (Arrays.sort), DataPersistence, SampleDataSeeder
├── controller/                  # MainController, FlightController, BookingController, PassengerAirlineController
└── view/                        # MainLayout, DashboardView, FlightsView, BookingView, ManageBookingsView, PassengersAirlinesView

src/main/resources/com/airline/styles.css  # Aviation Navy / Slate JavaFX CSS theme
src/test/java/com/airline/                 # 5 JUnit 5 test classes (33 tests)
docs/
├── UML_Class_Diagram.{puml,md,png}        # Chapter 13 UML (PlantUML, Mermaid, 5311×3167 PNG)
├── SkyLine_Presentation.{pdf,pptx}        # 14-slide presentation deck (15-min rubric order)
├── Presentation_Guide_and_Demo_Script.md  # Timed script, role template & Q&A cheat sheet
└── screenshots/*.png                      # Live 1240×780 JavaFX captures (ee43c54)
DESIGN.md / PRODUCT.md / .impeccable/      # Design system tokens, product brief & UI critique
flake.nix / flake.lock / .envrc            # Nix dev shell configuration
```

## Hard Constraints (Do Not Violate)
1. **Zero Multithreading (No Lecture 9):** Do not introduce `Thread`, `Runnable` (beyond existing synchronous `MainController` UI callbacks), `ExecutorService`, `CompletableFuture`, or background workers.
2. **Chapter 13 Class Design Guidelines:**
   - Member ordering: `static` constants/fields → `private` instance fields → constructors (no-arg + parameterized) → getters/setters → domain methods → `compareTo`/`toString`/`equals`/`hashCode`.
   - Immutable IDs (`airlineCode`, `flightNumber`, `seatNumber`, `passengerId`, `bookingId`, `bookingTime`) have getters only (no setters).
   - Return `Collections.unmodifiableList(...)` for collection getters; never pass static fields via constructor parameters; reference statics via `ClassName.member`.
   - **No derived data fields** (`arrivalTime`, `availableSeatCount`, `bookedSeatCount`, `occupancyRate`, `discountRate`, booking totals are always computed).
   - Reject `!Double.isFinite(val) || val < 0` and normalize `-0.0` → `0.0` on numeric prices/fees; use `Locale.ROOT` for case normalization and `Locale.US` for `String.format(...)`.
   - Validate ownership invariants (`Airline.addFlight`, `Passenger.addBooking`) and avoid split-brain airline instances in `ReservationSystem.addFlight`.
3. **Chapter 12 Exception Handling:**
   - Domain/service layer detects errors and throws checked `AirlineException` subclasses (`SeatAlreadyBookedException`, `FlightFullException`, `BookingNotFoundException`, `FlightNotFoundException`, `InvalidBookingException`, `NonRefundableException`), `IllegalArgumentException`, or `IOException`.
   - `ReservationSystem.processRefund(Refundable)` calls `booking.markRefunded()` directly for `Booking` items so already-`CANCELLED`/`REFUNDED` bookings throw `InvalidBookingException` (not misleading `NonRefundableException`).
   - Controllers catch specific exceptions in `try/catch/finally`, show JavaFX `Alert`s, and update the status bar cleanly. Simple null checks use `if` statements (never `try/catch`).
4. **JavaFX UI, Design System & Compiler Hygiene:**
   - Follow `DESIGN.md` and `PRODUCT.md`; preserve visible rubric terms (`Arrays.sort`, `Priceable`, `Refundable`, `SeatAlreadyBookedException`, `NonRefundableException`, `No Threads`).
   - Use `table.getColumns().addAll(List.of(...))` (never unchecked varargs) to maintain `0` `-Xlint:unchecked` warnings.
   - Do not modify public model/controller APIs or break `SampleDataSeeder` demo scenarios (unsorted initial flights, Omar Tarek with no passport for international flight demo, pre-booked domestic `MS-060` seat `2A`, international `EK-924` seat `1A`, and non-refundable charter `NC-401` seat `2D`).

## Verified Commands
- **Build & Test:** `mvn clean test` (expects `33 / 33` passing)
- **Run GUI:** `mvn javafx:run` (or run `com.airline.Launcher` in IntelliJ/Eclipse; optional `nix develop`)
- **Headless GUI Smoke Test:** `xvfb-run -a env MAVEN_OPTS="-Dprism.order=sw" mvn -q javafx:run -Djavafx.args="--smoke-test"`
- **Re-render UML PNG:** `plantuml -DPLANTUML_LIMIT_SIZE=8192 -tpng docs/UML_Class_Diagram.puml`
- **Re-export Presentation PDF:** `libreoffice --headless --convert-to pdf docs/SkyLine_Presentation.pptx --outdir docs/`

## Remaining Open Item
- **Team roster:** Group size and member names are pending. Placeholders `[Team Member 1..5]` / `[To be added]` exist in `README.md`, `docs/Presentation_Guide_and_Demo_Script.md`, `docs/SkyLine_Presentation.pptx`, and `docs/SkyLine_Presentation.pdf`. When provided, update those files and re-export the PDF.
