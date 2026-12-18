# Refactor Roadmap — DJE Airport Platform

## Phase 1 — Architecture, Design System & Media Assets
- Separate `PublicLayout` (header, language switcher FR/EN/AR + RTL, mobile drawer, footer) from `StaffLayout` (sidebar, topbar, breadcrumbs, user menu, notifications).
- Update `app.routes.ts` and `app.html` so public routes render in `PublicLayout` and staff routes render in `StaffLayout`.
- Define DJE Airport design tokens in `styles.css` (Midnight Navy, Warm Ivory, Mediterranean Turquoise, Sand, semantic status colors, tabular numerals for flight boards).
- Generate/store local high-resolution photography in `frontend/public/images/` (hero terminal/aircraft, Djerba coastline, lounge, airport services).
- Implement `I18nService` + `TranslatePipe` (`fr` default, `en`, `ar` with automatic `dir="rtl"`).

## Phase 2 — Public Airport Website
- `/` Homepage: Hero with integrated Flight Search, Live Flight Board preview (Departures/Arrivals), Airport Services grid, Partner Airlines strip, Discover Djerba showcase, Active Announcements.
- `/flights`: Full Arrivals & Departures board connected to backend with search, airline, date, and status filters.
- `/flights/:id`: Flight detail view with schedule, terminal/gate, airline, capacity, and direct "Book this flight (Demo)" CTA.
- `/airlines`: Partner airlines directory from backend.
- `/services`, `/services/parking`, `/services/transport`, `/services/baggage`, `/services/assistance`: Practical airport guides & service details.
- `/travel-guide`, `/announcements`, `/contact`: Destination guide, live announcements, and contact/support form.

## Phase 3 — Guest Booking & Backend Security Hardening
- Backend `PublicAirportController` + `PublicBookingService`:
  - `GET /api/public/vols` & `GET /api/public/vols/{id}` (enriched with airline, terminal, gate, direction).
  - `GET /api/public/compagnies` (read-only partner airlines).
  - `POST /api/public/bookings` (transactional guest booking: creates/reuses `Passager`, creates `Reservation`, optional seat assignment, simulated DEMO `Paiement`, issues `Billet`, duplicate-submission protection).
  - `POST /api/public/contact` (public inquiry).
- Rate limiting filter (`PublicRateLimitFilter`) on `/api/public/bookings`, `/api/espace-passager/recherche`, and `/api/public/contact`.
- Harden `SecurityConfig.java`: require authentication for staff-only passenger/baggage/boarding/checkpoint endpoints while keeping public endpoints explicitly open.
- Frontend `/booking`, `/booking/confirmation`, and `/my-booking` (reference + email lookup).
- Add backend security & guest-booking unit/integration tests.

## Phase 4 — Staff Portal Upgrade
- Add `/staff` Overview Dashboard using real backend endpoints (`/api/operations/tableau-de-bord`, `/api/vols`, `/api/communication/annonces/actives`, `/api/passagers`, `/api/reservations`).
- Upgrade `StaffLayout` visual polish, breadcrumbs, and role-based navigation without removing any existing module or CRUD capability.

## Phase 5 — Verification & Browser QA
- Run `mvn test` (or verify compilation/tests if JDK 21/Maven available), `ng test --watch=false`, `ng build`.
- Start frontend (and backend if available / mock-verified fallback check) and inspect in real browser across desktop (1440px) and mobile (375px) viewports, capturing all 7 required screenshots.
