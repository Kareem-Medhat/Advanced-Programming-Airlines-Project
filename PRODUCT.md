# Product

<!-- impeccable:product-schema 1 -->

## Platform

desktop

## Users

- **Primary — Course Presenters (Students):** Demonstrating SkyLine live in a 15-minute CSE 331/339 defense, stepping sequentially through OOP polymorphism, generic sorting (`Arrays.sort`), exception handling, JavaFX MVC property binding, and cabin seat booking.
- **Secondary — Course Graders (Instructors & TAs):** Evaluating the live GUI and codebase against the CSE 331/339 rubric, inspecting runtime class behavior, exception recovery, and design cleanliness.

## Product Purpose

SkyLine is a JavaFX Airline Reservation System built for CSE 331 / CSE 339 (Advanced Computer Programming, Fall 2026). It models airlines, polymorphic flights (`DomesticFlight`, `InternationalFlight`, `CharterFlight`), cabin seats, passengers, and bookings—making core OOP, interface contracts (`Priceable`, `Refundable`, `Comparable<Flight>`), generic sorting, and checked exception handling immediately visible and verifiable in an interactive desktop interface.

Success means every rubric item can be demonstrated cleanly without crashes, ambiguity, or dead ends during a live demo while feeling like a cohesive, credible operations tool.

## Positioning

Unlike a generic CRUD form app, SkyLine exposes its object-oriented architecture directly through domain operations—live `Priceable` fare breakdowns, runtime polymorphism inspection, interactive cabin seat booking that surfaces `SeatAlreadyBookedException`, and type-safe `Refundable` enforcement that catches `NonRefundableException` on Charter flights.

## Operating Context

- Desktop JavaFX application (minimum 1024×680, default 1240×780) launched via `mvn javafx:run` or `com.airline.Launcher`, often shown on a classroom projector or screen-share during a timed 15-minute demo.
- Pre-seeded via `SampleDataSeeder` with unsorted flights, a domestic-only passenger (no passport), and refundable/non-refundable bookings so every demo scenario works immediately on startup.
- Accompanied by a 33-test JUnit 5 suite (`mvn test`), headless smoke test (`--smoke-test`), UML diagrams (`docs/UML_Class_Diagram.*`), a 14-slide presentation deck (`docs/SkyLine_Presentation.pdf` & `.pptx`) with live UI screenshots (`docs/screenshots/*.png`), presentation script (`docs/Presentation_Guide_and_Demo_Script.md`), design system (`DESIGN.md`, `.impeccable/*`), and optional Nix dev shell (`flake.nix`).

## Capabilities and Constraints

- **Views (5):** Operations Dashboard (`DashboardView`), Flights & Generic Sorting (`FlightsView`), Book a Seat Cabin Map (`BookingView`), Manage Bookings & Refunds (`ManageBookingsView`), and Passengers & Airlines Registry (`PassengersAirlinesView`), hosted inside `MainLayout` (`BorderPane`).
- **Technical Constraints:** Pure JavaFX + CSS (`src/main/resources/com/airline/styles.css`), JDK 17+, Maven 3.8+, zero multithreading, no derived fields in model classes, and all public model/controller APIs and JUnit 5 tests must remain intact.
- **Rubric-First Terminology:** Explicit OOP and grading terms (`Arrays.sort`, `Priceable`, `Refundable`, `SeatAlreadyBookedException`, `NonRefundableException`, `No Threads`) must remain visible in the UI for live demo clarity.
- **Exports:** Local CSV export (`data/flights_export.csv`, `data/bookings_export.csv`).

## Brand Commitments

- **Name:** SkyLine — Airline Reservation System.
- **Voice:** Clear, direct, technical-operational; pairs aviation dispatch clarity with transparent CSE 331/339 rubric signposting.
- **Identity:** Aviation navy and cool slate operational aesthetic.

## Evidence on Hand

- Seeded dataset in `src/main/java/com/airline/service/SampleDataSeeder.java`.
- Presentation script, 14-slide deck (`docs/SkyLine_Presentation.pdf` & `.pptx`), live screenshots (`docs/screenshots/*.png`), and rubric checklist in `README.md` and `docs/Presentation_Guide_and_Demo_Script.md`.
- Design system tokens and UI critique in `DESIGN.md` and `.impeccable/`.
- UML documentation in `docs/UML_Class_Diagram.png`, `.puml`, and `.md`.
- Automated verification: 33 JUnit 5 tests in `src/test/java/com/airline/` (0 unchecked warnings) and `--smoke-test` flag in `AirlineApp.java`.
- Optional reproducible environment via `flake.nix` / `.envrc`.
- No external APIs, authentication, or real payment gateways (do not fabricate network/live-flight claims).

## Product Principles

1. **Rubric Visibility Without Clutter:** Keep OOP concepts, polymorphic outputs, and exception hooks immediately demonstrable without drowning the screen in raw developer text.
2. **State Always Confirmed:** Every booking, cancellation, refund, filter, sort, registration, and caught exception must update live KPIs, tables, and the status bar coherently.
3. **Prevent Accidental Errors, Preserve Intentional Demos:** Guard destructive or invalid user flows cleanly while keeping deliberate exception triggers (occupied seat click, Charter refund, missing passport on international flight) effortless to demonstrate.
4. **Projector-Ready Clarity:** Prioritize scanability, strong contrast, aligned numeric columns, and crisp visual hierarchy at 1024×680 through 1240×780.

## Accessibility & Inclusion

- Keyboard-accessible controls, visible focus states, WCAG AA text contrast (≥4.5:1), and non-color-only status indicators for cabin seat states and booking/refund statuses.
