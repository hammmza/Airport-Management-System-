# DJE Airport — Demo Access & Test Scenarios

This platform provides three isolated experiences sharing one synthetic **DEMO DATA** database (`-90 days` to `+30 days` of flights, passengers, reservations, tickets, check-ins, and baggage).

> **Important:** All flights, bookings, and simulated payments are **DEMO ONLY**. Never enable `DEMO_SEED_ENABLED=true` in a production deployment.

---

## 1. Environment Variables & Startup

```powershell
# PostgreSQL password (required)
$env:DB_PASSWORD = "your_postgres_password"

# Demo accounts password (8+ chars, used for both staff & passenger demo accounts)
$env:DEMO_PASSWORD = "DemoPassword2026"

# Optional Super Admin account
$env:SUPERADMIN_EMAIL = "superadmin@airport.tn"
$env:SUPERADMIN_PASSWORD = "SuperAdminPassword2026"

# Demo dataset seeder (true by default in dev; set false in production)
$env:DEMO_SEED_ENABLED = "true"
```

Start backend & frontend:
```powershell
cd backend
mvn spring-boot:run

# In a second terminal:
cd frontend
npm start
```

---

## 2. Demo Accounts

### A. Guest Experience (No Login)
- Open `http://localhost:4200/`
- Browse flights (`/flights`), airlines (`/airlines`), services (`/services`), access (`/airport-access`), gallery (`/gallery`), travel guide (`/travel-guide`), and complete a **Guest Demo Booking** (`/booking`) or retrieve one (`/my-booking`).

### B. Passenger Portal (`/connexion` → `/passenger-portal`)
All seeded demo passengers use the password configured in `DEMO_PASSWORD` (default fallback in `DemoDataSeeder`: `DemoPassenger2026!` if `DEMO_PASSWORD` is unset):
- `yasmine.benali@passenger.test`
- `karim.trabelsi@passenger.test`
- `sofia.mansouri@passenger.test`
- `mehdi.gharbi@passenger.test`
- `claire.laurent@passenger.test`
- `lukas.meyer@passenger.test`

*Security isolation:* Passenger accounts hold `ROLE_PASSENGER` + `PASSENGER_PORTAL` and are blocked (`403 Forbidden`) from all staff and admin endpoints (`/api/analytics/**`, `/api/passagers/**`, `/api/operations/**`, `/api/cms/**`).

### C. Staff & Admin Portal (`/connexion` → `/staff`)
Staff accounts receive the password configured in `DEMO_PASSWORD`:
- `admin@airport.tn` — Full administrative access + CMS + BI Dashboard
- `operations@airport.tn` — Flight operations, fleet, gates, runways, ground handling
- `facturation@airport.tn` — Commercial billing, contracts, budgets
- `rh@airport.tn` — Human resources & audit logs
- `technicien@airport.tn` — Maintenance & equipment incidents
- `parking@airport.tn` — Parking & transport
- `stock@airport.tn` — Procurement & inventory

---

## 3. Resetting / Reseeding Demo Data
`DemoDataSeeder` runs idempotently at startup when `vol` has fewer than 60 flights. To reseed cleanly in local development, truncate or recreate `airport_db` and restart `mvn spring-boot:run`.
