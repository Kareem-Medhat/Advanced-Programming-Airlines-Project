---
target: src/main/java/com/airline/view
target_identity: skyline-javafx-views
title: SkyLine — Airline Reservation System
total_score: 26
max_score: 40
p0_count: 0
p1_count: 4
p2_count: 3
p3_count: 1
closed: true
---

Method: design review only (detector not applicable, native platform)

## Design Health Score

| # | Heuristic | Score | Key Issue |
|---|-----------|-------|-----------|
| 1 | Visibility of System Status | 3 | No active-sort highlight or live filter count in `FlightsView`; missing focus/disabled states (F1, F4 -> 4) |
| 2 | Match System / Real World | 3 | Clear aviation + rubric terminology; `Export Bookings CSV` duplicates global `Export CSV Reports` (F8 -> 4) |
| 3 | User Control and Freedom | 2 | Add Flight modal lacks `Esc` cancel; no confirmation before destructive booking cancellation (F2, F6 -> 3) |
| 4 | Consistency and Standards | 2 | Unstyled Modena `TableView`/`TabPane`/`ComboBox`/`TextField`; inline KPI borders; missing `Locale.US` in `ManageBookingsView` (F1, F5 -> 3) |
| 5 | Error Prevention | 2 | `Confirm Booking`, `Cancel Booking`, and `Process Refund` enabled with no selection; no cancel confirmation; buried missing-passport warning (F2, F7 -> 3) |
| 6 | Recognition Rather Than Recall | 3 | Cabin seats lack tooltips and non-color booked/selected markers; empty booking history list lacks placeholder (F3, F6 -> 4) |
| 7 | Flexibility and Efficiency | 2 | Filter fields don't submit on `Enter`; no `Ctrl+1..5` view accelerators for live demo (F4, F7 -> 3) |
| 8 | Aesthetic and Minimalist Design | 3 | Strong navy/slate direction undermined by default Modena table/tab chrome and left-aligned numeric columns (F1, F5 -> 4) |
| 9 | Error Recovery | 3 | Clear exception alerts and status bar updates, though form errors only surface post-submit (F2, F7 -> 4) |
| 10 | Help and Documentation | 3 | Helpful view subtitles and inspector prompts; seat tooltips and table empty states missing (F3, F8 -> 4) |
| **Total** | | **26/40** | **Acceptable** |

## All Findings

| ID | P | H | Where | What | Fix |
|----|---|---|-------|------|-----|
| F1 | P1 | H4 | `styles.css` | Unstyled Modena `TableView`, `TabPane`, `ComboBox`, `TextField`, `ListView`; missing `:focused`, `:pressed`, `:disabled`, and `.seat-btn:hover` states | Style all JavaFX controls in `styles.css` to match the Flight Dispatch Desk palette and add focus/pressed/disabled states |
| F2 | P1 | H5 | `BookingView.java`, `ManageBookingsView.java` | Action buttons enabled with no selection; destructive cancellation has no confirmation dialog | Disable `Confirm Booking` until a seat is selected; disable `Cancel Booking` / `Process Refund` until a row is selected; add `AlertType.CONFIRMATION` before cancelling |
| F3 | P1 | H6 | `BookingView.java`, `styles.css` | Cabin seat map relies on color alone for Booked/Selected states and lacks tooltips | Add text status markers (`Booked`, `Selected`), rich seat tooltips with class/position/price, and hover/focus CSS |
| F4 | P1 | H7 | `FlightsView.java` | Filter inputs ignore `Enter` key; no active-sort highlight or match count | Trigger `applyFilter()` on `Enter` and type selection; highlight active sort button; display live flight count |
| F5 | P2 | H4 | `styles.css`, `DashboardView.java`, `FlightsView.java`, `ManageBookingsView.java` | Low contrast on `.sidebar-footer-label` (`#627D98` on `#102A43`), inline KPI border colors, left-aligned price/count columns, missing `Locale.US` | Raise footer contrast to `#9FB3C8`, move KPI accents to CSS classes, right-align numeric columns, add `Locale.US` |
| F6 | P2 | H3 | `FlightsView.java`, `PassengersAirlinesView.java` | Add Flight dialog lacks `Esc` cancel; blank `ListView` when no passenger selected | Set `cancelBtn.setCancelButton(true)` and add `ListView` / `TableView` empty placeholders |
| F7 | P2 | H7 | `MainLayout.java`, `BookingView.java` | No keyboard shortcuts (`Ctrl+1..5`) for presenter speed; missing-passport warning buried in monospace `TextArea` | Add `Ctrl+1..5` scene accelerators and an inline passport warning banner in `BookingView` |
| F8 | P3 | H8 | `ManageBookingsView.java`, views | `Export Bookings CSV` duplicates global header action with competing accent prominence; generic empty table text | Demote toolbar export to `secondary-btn` with matching label; add domain-specific table placeholders |
