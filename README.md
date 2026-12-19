# SkyLine — Airline Reservation System

**CSE 331 / CSE 339: Advanced Computer Programming (Fall 2026)**

A JavaFX Airline Reservation System built with strict adherence to **Chapter 13 OOP & Class Design Guidelines**, **Chapter 12 Exception Handling**, **Lectures 07–08 JavaFX MVC**, and **JUnit 5 Unit Testing**.

> **Team Members:** `[To be added]` — see [`docs/Presentation_Guide_and_Demo_Script.md`](docs/Presentation_Guide_and_Demo_Script.md).

---

## Course Rubric Checklist

| Category | Weight | Implemented In |
|---|---|---|
| **Correct UML** | 1 mark | [`docs/UML_Class_Diagram.png`](docs/UML_Class_Diagram.png), [`.puml`](docs/UML_Class_Diagram.puml), [`.md`](docs/UML_Class_Diagram.md) |
| **OOP Concepts & Extensibility** | 5 marks | Abstract `Flight` + 3 subclasses (`DomesticFlight`, `InternationalFlight`, `CharterFlight`), interfaces (`Priceable`, `Refundable`, `Comparable<Flight>`), strict encapsulation, no derived fields, static counters |
| **Generic Sort (Bold Entity: Flights)** | included | `SortUtils.genericSort(T[])` wrapping `java.util.Arrays.sort(array)` + `Flight.compareTo(Flight)` |
| **Exception Handling** | 1 mark | `AirlineException` checked hierarchy (6 domain exceptions) + `IllegalArgumentException` + `IOException` + `try/catch/finally` in GUI controllers |
| **GUI (JavaFX MVC)** | 2 marks | Pure JavaFX + CSS (`styles.css`), 5 views (`DashboardView`, `FlightsView`, `BookingView`, `ManageBookingsView`, `PassengersAirlinesView`), property binding, interactive cabin seat map |
| **Working Demo** | 1 mark | Pre-seeded realistic dataset (`SampleDataSeeder`) with unsorted flights, domestic-only passenger (no passport), and refundable/non-refundable bookings |
| **Bonus: Unit Testing (JUnit 5)** | +1 mark | 33 tests across 5 test classes in `src/test/java/com/airline/` (`@BeforeEach`, `@DisplayName`, `@RepeatedTest`, `assertAll`, `assertThrows`, `@TempDir`) |
| **Bonus: Presentation Pack** | +1 mark | 14-slide deck: [`docs/SkyLine_Presentation.pdf`](docs/SkyLine_Presentation.pdf) (LMS-ready) & [`.pptx`](docs/SkyLine_Presentation.pptx), plus speaker script in [`docs/Presentation_Guide_and_Demo_Script.md`](docs/Presentation_Guide_and_Demo_Script.md) |

---

## UML Class Diagram

![SkyLine Airline Reservation System UML Class Diagram](docs/UML_Class_Diagram.png)

*(GitHub-rendered Mermaid version available in [`docs/UML_Class_Diagram.md`](docs/UML_Class_Diagram.md).)*

---

## Project Structure

```text
src/
├── main/java/com/airline/
│   ├── Launcher.java                # IDE-friendly entry point
│   ├── AirlineApp.java              # JavaFX Application subclass
│   ├── model/
│   │   ├── Priceable.java           # <<interface>>
│   │   ├── Refundable.java          # <<interface>>
│   │   ├── Airline.java
│   │   ├── Flight.java              # abstract class implements Comparable<Flight>, Priceable
│   │   ├── DomesticFlight.java      # extends Flight implements Refundable
│   │   ├── InternationalFlight.java # extends Flight implements Refundable
│   │   ├── CharterFlight.java       # extends Flight (non-refundable)
│   │   ├── Seat.java                # implements Priceable
│   │   ├── Passenger.java
│   │   ├── Booking.java             # implements Priceable, Refundable
│   │   └── enums/                   # FlightStatus, SeatClass, BookingStatus, LoyaltyTier
│   ├── exception/                   # AirlineException + 6 domain subclasses
│   ├── service/                     # ReservationSystem, SortUtils, DataPersistence, SampleDataSeeder
│   ├── controller/                  # MainController, FlightController, BookingController, PassengerAirlineController
│   └── view/                        # MainLayout, DashboardView, FlightsView, BookingView, ManageBookingsView, PassengersAirlinesView
├── main/resources/com/airline/
│   └── styles.css                   # Clean aviation JavaFX CSS theme
└── test/java/com/airline/           # 5 JUnit 5 test classes (33 tests)
```

---

## Prerequisites & How to Run

- **JDK 17+** (tested on OpenJDK 21)
- **Apache Maven 3.8+**

### Run the JavaFX GUI
```bash
mvn javafx:run
```
*(Or in IntelliJ/Eclipse, import as a Maven project and run `com.airline.Launcher`.)*

### Run the JUnit 5 Test Suite
```bash
mvn test
```

### Headless Smoke Test (Linux CI/VM)
```bash
xvfb-run -a env MAVEN_OPTS="-Dprism.order=sw" mvn -q javafx:run -Djavafx.args="--smoke-test"
```

---

## Architecture Highlights

- **Zero Multithreading**: Strictly focused on OOP, exception handling, JavaFX MVC, and unit testing.
- **No Derived Fields**: Values such as `Flight.getArrivalTime()`, `Flight.getAvailableSeatCount()`, `Flight.getOccupancyRate()`, `Booking.calculatePrice()`, and `Passenger.getDiscountRate()` are always computed on demand.
- **Selective Interface Adoption**: `DomesticFlight` and `InternationalFlight` implement `Refundable`, whereas `CharterFlight` intentionally does not—making refund enforcement type-safe and clear during the live demo.
