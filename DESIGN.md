---
name: SkyLine — Airline Reservation System
description: Aviation dispatch desktop design system for JavaFX operations and live OOP demonstration.
colors:
  aviation-navy: "#0F2942"
  cockpit-navy: "#102A43"
  horizon-navy: "#164066"
  sky-blue: "#1E88E5"
  sky-blue-deep: "#1565C0"
  runway-teal: "#00897B"
  runway-teal-deep: "#00695C"
  cabin-canvas: "#F4F7FA"
  surface-white: "#FFFFFF"
  surface-tint: "#F8FAFC"
  status-bar-bg: "#E6ECF2"
  border-hairline: "#DCE3EB"
  border-control: "#BCCCDC"
  ink-primary: "#0F2942"
  ink-secondary: "#334E68"
  ink-muted: "#627D98"
  sidebar-ink: "#D9E2EC"
  sidebar-muted: "#9FB3C8"
  amber-first-bg: "#FFF3E0"
  amber-first-border: "#FB8C00"
  amber-first-ink: "#E65100"
  emerald-economy-bg: "#E8F5E9"
  emerald-economy-border: "#43A047"
  emerald-economy-ink: "#1B5E20"
  crimson-alert-bg: "#FFF5F5"
  crimson-alert-border: "#EF9A9A"
  crimson-alert-ink: "#C62828"
  crimson-booked-bg: "#FFCDD2"
  crimson-booked-border: "#E53935"
  crimson-booked-ink: "#B71C1C"
typography:
  view-title:
    fontFamily: "System"
    fontSize: "22px"
    fontWeight: 700
  header-title:
    fontFamily: "System"
    fontSize: "20px"
    fontWeight: 700
  kpi-value:
    fontFamily: "System"
    fontSize: "24px"
    fontWeight: 700
  card-title:
    fontFamily: "System"
    fontSize: "14px"
    fontWeight: 700
  body:
    fontFamily: "System"
    fontSize: "13px"
    fontWeight: 400
  subtitle:
    fontFamily: "System"
    fontSize: "12.5px"
    fontWeight: 400
  label-small:
    fontFamily: "System"
    fontSize: "11px"
    fontWeight: 700
  inspector-mono:
    fontFamily: "Monospaced"
    fontSize: "12px"
    fontWeight: 400
rounded:
  xs: "3px"
  sm: "4px"
  md: "6px"
  lg: "8px"
spacing:
  xs: "6px"
  sm: "10px"
  md: "14px"
  lg: "18px"
  xl: "22px"
components:
  button-primary:
    backgroundColor: "{colors.sky-blue}"
    textColor: "{colors.surface-white}"
    rounded: "{rounded.md}"
    padding: "8px 16px"
  button-primary-hover:
    backgroundColor: "{colors.sky-blue-deep}"
  button-accent:
    backgroundColor: "{colors.runway-teal}"
    textColor: "{colors.surface-white}"
    rounded: "{rounded.md}"
    padding: "8px 16px"
  button-accent-hover:
    backgroundColor: "{colors.runway-teal-deep}"
  button-secondary:
    backgroundColor: "{colors.surface-white}"
    textColor: "{colors.cockpit-navy}"
    rounded: "{rounded.md}"
    padding: "7px 14px"
  button-danger-outline:
    backgroundColor: "{colors.crimson-alert-bg}"
    textColor: "{colors.crimson-alert-ink}"
    rounded: "{rounded.md}"
    padding: "7px 14px"
  card:
    backgroundColor: "{colors.surface-white}"
    rounded: "{rounded.lg}"
    padding: "14px"
  kpi-card:
    backgroundColor: "{colors.surface-white}"
    rounded: "{rounded.lg}"
    padding: "14px 16px"
  nav-item:
    backgroundColor: "transparent"
    textColor: "{colors.sidebar-ink}"
    rounded: "{rounded.md}"
    padding: "10px 14px"
  nav-item-active:
    backgroundColor: "{colors.sky-blue}"
    textColor: "{colors.surface-white}"
    rounded: "{rounded.md}"
    padding: "10px 14px"
---

# Design System: SkyLine — Airline Reservation System

## Overview

**Creative North Star: "The Flight Dispatch Desk"**

SkyLine is designed as an operational flight dispatch desk: calm, structured, and immediately legible under classroom projection or live demonstration. A deep aviation-navy shell (header and sidebar) anchors navigation and system identity, while a cool slate workspace (`#F4F7FA`) hosts crisp white instrument cards (`#FFFFFF`) bordered by fine hairlines (`#DCE3EB`). Every data surface—KPI metrics, flight schedules, cabin seat map, and polymorphism inspectors—reads like a calibrated panel rather than a marketing page.

The visual language avoids ornamental gradients, soft drop-shadow bloat, and decorative badges. Color is reserved strictly for interactive affordance (Sky Blue primary actions, Runway Teal secondary creation/booking actions) and semantic state (cabin class tiers, booked/occupied danger, and KPI accent bars).

**Key Characteristics:**
- Dark aviation-navy command frame (`#0F2942`–`#102A43`) paired with high-contrast light operational workspace (`#F4F7FA` / `#FFFFFF`).
- Flat, hairline-bordered cards (`1px #DCE3EB`) with tonal contrast instead of heavy drop shadows.
- Dedicated monospace inspector surfaces (`#F8FAFC`) for transparent `Priceable`, `Refundable`, and runtime subclass readouts.
- Color-coded yet clearly labeled cabin seat grid (First, Business, Economy, Selected, Booked).

## Colors

A disciplined aviation palette built on deep navy chrome, cool slate neutrals, Sky Blue primary actions, Runway Teal creation accents, and semantic cabin/status hues.

### Primary
- **Aviation Navy** (`#0F2942`): Header start stop, view titles, KPI values, and primary headings.
- **Cockpit Navy** (`#102A43`): Sidebar surface, card titles, secondary button text, and inspector text.
- **Horizon Navy** (`#164066`): Header right gradient stop for subtle directional depth.
- **Sky Blue** (`#1E88E5`): Primary action buttons (`.primary-btn`, `.header-action-btn`), active navigation pill, and Business-class seat border.
- **Sky Blue Deep** (`#1565C0`): Primary button hover state and selected cabin seat fill.

### Secondary
- **Runway Teal** (`#00897B`): Accent creation and booking CTAs (`.accent-btn` — Book a Seat, + Add Flight, Export CSV).
- **Runway Teal Deep** (`#00695C`): Accent button hover state.

### Semantic & Cabin States
- **First Class Amber** (`#FFF3E0` bg / `#FB8C00` border / `#E65100` ink): First-class cabin seats and Active Bookings KPI top bar.
- **Economy Emerald** (`#E8F5E9` bg / `#43A047` border / `#1B5E20` ink): Economy cabin seats; Confirmed Revenue KPI uses deep green (`#2E7D32`).
- **Crimson Alert** (`#FFF5F5` bg / `#EF9A9A` border / `#C62828` ink): Destructive/exception-demo outline buttons (`.danger-outline-btn`).
- **Crimson Booked** (`#FFCDD2` bg / `#E53935` border / `#B71C1C` ink): Occupied cabin seats on the interactive seat map.

### Neutral
- **Cabin Canvas** (`#F4F7FA`): Application and view background (`.app-root`, `.view-container`).
- **Surface White** (`#FFFFFF`): Card, toolbar, KPI card, and secondary button backgrounds.
- **Surface Tint** (`#F8FAFC`): Read-only monospace inspector inner background (`.inspector-area`).
- **Status Bar Mist** (`#E6ECF2`): Bottom status bar background with `#CBD5E1` top rule.
- **Border Hairline** (`#DCE3EB`) & **Control Border** (`#BCCCDC`): Structural card borders and secondary button outlines.
- **Ink Secondary** (`#334E68`) & **Ink Muted** (`#627D98`): Subtitles, status text, legend labels, and uppercase KPI labels.

### Named Rules
- **The Signal-Only Color Rule.** Never apply saturated hues to decorative containers; reserve Sky Blue, Runway Teal, Amber, Emerald, and Crimson strictly for interactive controls, active navigation, KPI top accents, and cabin/booking states.
- **The Dark Frame, Bright Deck Rule.** Keep navigation and global chrome in Aviation/Cockpit Navy (`#0F2942`–`#102A43`) and all working data surfaces in Cabin Canvas (`#F4F7FA`) and Surface White (`#FFFFFF`) so the eye lands immediately on operational tables and the seat map.

## Typography

**Display / Body / Label-Mono Fonts:** Native OS `System` sans-serif for all UI chrome, tables, and headings; `Monospaced` for structured runtime inspection and itemized fare receipts. Native system fonts guarantee crisp subpixel rendering across Linux, macOS, and Windows JVMs without bundle bloat.

### Hierarchy
- **KPI Value** (700, `24px`, Aviation Navy `#0F2942`): Large scannable metric readouts inside `.kpi-card`.
- **View Title** (700, `22px`, Aviation Navy `#0F2942`): Top heading of each of the 5 operational views.
- **Header Title** (700, `20px`, White `#FFFFFF`): Global application brand in `.header-bar`.
- **Card Title** (700, `14px`, Cockpit Navy `#102A43`): Section titles for tables, forms, cabin map, and inspectors.
- **Body / Controls** (400, `13px`, Cockpit Navy `#102A43`): Default root text, table cells, navigation items, and buttons.
- **Subtitle** (400, `12.5px`, Slate `#486581`): Contextual view descriptions directly under `.view-title`.
- **Inspector Monospace** (400, `12px`, `Monospaced`, `#102A43`): Structured key-value readouts in `.inspector-area`.
- **Micro Labels** (700, `10px`–`11px`, Muted `#627D98` / `#829AB1`): Uppercase section headers (`NAVIGATION`, `STATUS:`, KPI labels) and seat column headers.

## Layout

- **Shell:** `BorderPane` (`MainLayout`) at default `1240×780`, minimum `1024×680`.
- **Header:** Full-width top bar (`padding: 14px 22px`, `16px` HBox gap).
- **Sidebar:** Fixed `220px` preferred width (`padding: 18px 12px`, `8px` VBox gap).
- **Center Views:** `VBox` containers with `22px` outer padding and `14px`–`18px` vertical spacing between bands (heading → toolbar → primary table/split → inspector card).
- **Split Panes:** Horizontal `HBox` (`14px`–`18px` gap) pairing a flexible primary surface (`HBox.setHgrow ALWAYS`) with a fixed-width `340px` right summary/history panel (`minWidth: 300px`).
- **Status Bar:** Full-width footer (`padding: 8px 18px`, `10px` gap) bound to `MainController.statusMessageProperty()`.

## Elevation & Depth

SkyLine uses **flat tonal layering with hairline borders** rather than drop shadows:
- Level 0 (Frame): Aviation/Cockpit Navy (`#0F2942` / `#102A43`) separated by deep navy borders (`#0B1F33`).
- Level 1 (Workspace Canvas): Cabin Canvas (`#F4F7FA`).
- Level 2 (Cards & Toolbars): Surface White (`#FFFFFF`) with `1px solid #DCE3EB` border.
- Level 3 (Inset Readouts): Surface Tint (`#F8FAFC`) inside `.inspector-area` with `1px solid #DCE3EB`.

**The Hairline Over Shadow Rule.** Separate cards and toolbars using `1px` `#DCE3EB` borders against `#F4F7FA` rather than blurred drop shadows, preserving crisp edges on low-DPI classroom projectors.

## Shapes

- **Cards & Toolbars:** Gently rounded corners (`8px` radius).
- **Buttons, Nav Items, & Cabin Seats:** Crisp control corners (`6px` radius).
- **Inset Text Areas:** Tight technical corners (`4px` radius).
- **Legend Swatches:** Compact square chips (`16×16px`, `3px` radius, `1px` border).
- **KPI Accent:** Top-only `4px` colored border (`-fx-border-width: 4 1 1 1`) paired with `1px` `#DCE3EB` side/bottom borders via `.kpi-navy`, `.kpi-blue`, `.kpi-teal`, `.kpi-amber`, and `.kpi-green`.

## Components

- **Primary Button (`.primary-btn`):** Solid operational commitment — Sky Blue (`#1E88E5`) fill, white bold text, `6px` radius, `8px 16px` padding, `#1565C0` hover.
- **Accent Button (`.accent-btn`):** Creation & booking entry — Runway Teal (`#00897B`) fill, white bold text, `6px` radius, `8px 16px` padding, `#00695C` hover.
- **Secondary Button (`.secondary-btn`):** Supporting filter/sort/cancel actions — White fill, Cockpit Navy text, `1px #BCCCDC` border, `6px` radius, `7px 14px` padding, `#F0F4F8` hover.
- **Danger Outline Button (`.danger-outline-btn`):** Destructive or exception-trigger controls — `#FFF5F5` fill, `#C62828` bold text, `1px #EF9A9A` border, `6px` radius, `7px 14px` padding, `#FFEBEE` hover.
- **Sidebar Navigation Button (`.nav-button` / `.nav-button-active`):** Full-width left-aligned pill (`10px 14px` padding, `6px` radius), transparent idle (`#D9E2EC`), `#1C3D5A` hover, Sky Blue (`#1E88E5`) bold active state.
- **KPI Card (`.kpi-card`):** White `8px`-rounded card (`14px 16px` padding) with `4px` color-coded top accent, uppercase `10.5px` label, and `24px` bold bound metric.
- **Cabin Seat Button (`.seat-btn`):** `82×42px` bold `12px` button (`6px` radius) styled by state class (`.seat-first`, `.seat-business`, `.seat-economy`, `.seat-selected`, `.seat-booked`), with `✓`/`×` state suffixes and tooltips.
- **Polymorphism & Fare Inspector (`.inspector-area`):** Read-only `Monospaced` `12px` `TextArea` on `#F8FAFC` with `#DCE3EB` border.

## Do's and Don'ts

### Do:
- **Do** use Sky Blue (`#1E88E5`) for the single primary action per toolbar or form and Secondary (`#FFFFFF` / `#BCCCDC`) for supporting actions.
- **Do** keep every view inside the `22px` outer padding and `14px`–`18px` vertical rhythm of `.view-container`.
- **Do** update `MainController.statusMessageProperty()` on every user action and caught exception so the bottom status bar stays authoritative.
- **Do** preserve visible OOP/rubric signifiers (`Arrays.sort`, `Priceable`, `Refundable`, exception triggers) in labels and inspectors.

### Don't:
- **Don't** introduce heavy drop shadows or multi-color gradients inside workspace cards; keep cards flat (`#FFFFFF` + `1px #DCE3EB`).
- **Don't** rely on color alone to distinguish seat states or refund eligibility—pair hues with clear text/indicators and visible focus outlines.
- **Don't** add background threads or derived model fields to drive UI updates; keep updates synchronous via `MainController.refreshAllViews()` and JavaFX property binding.
