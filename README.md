# DJE Airport — Système de Gestion Aéroportuaire

Plateforme web full-stack dédiée à la gestion de l’**Aéroport International de Djerba–Zarzis (`DJE / DTTJ`)**, combinant un portail voyageur public multilingue (`FR / EN / AR`), un espace passager personnel et un centre de contrôle des opérations aéroportuaires (AOCC).

## Architecture

```text
Navigateur → Angular 21 (localhost:4200) → API REST Spring Boot 4.1 (localhost:8080/api) → PostgreSQL 18 (airport_db)
                                                    │
                                          Spring Security · JWT Stateless
                                                    │
                                          Flyway · 24 migrations SQL (V1–V121)
```

## Fonctionnalités principales

- **Portail voyageurs (public)** — consultation en direct des départs et arrivées (`/flights`), compagnies aériennes (`/airlines`), services de l’aérogare (`/services`), accès & transports, réservation de billet en 4 étapes (`/booking`) et suivi de dossier (`/my-booking`).
- **Espace passager isolé (`/passenger-portal`)** — authentification JWT (`ROLE_PASSENGER`), consultation des voyages à venir et passés, enregistrement en ligne, suivi des bagages et réclamations.
- **Centre de contrôle & Portails métiers (`/staff`)** — tableau de bord AOCC (`GET /api/analytics/overview`), vols du jour, flotte, pistes & portes, passagers, parking & navettes, facturation, achats & stocks, fret & communication, RH & contrôle d’accès, maintenance & incidents, administration et CMS.
- **Interface multilingue** — français, anglais et arabe avec bascule automatique de direction (`LTR / RTL`).

## Démarrage local

### Prérequis
- Java 21 (JDK) et Maven 3.9+
- Node.js 20+ / npm
- PostgreSQL 16+ (base `airport_db`)

### 1. Base de données & Backend

Créer la base PostgreSQL `airport_db`, puis lancer le backend :

```powershell
cd backend
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<mot-de-passe-postgresql>"
$env:JWT_SECRET = "<cle-secrete-32-caracteres-minimum>"
$env:INITIAL_ACCOUNT_PASSWORD = "<mot-de-passe-initial-8-caracteres>"
mvn spring-boot:run
```

Flyway applique automatiquement les migrations SQL (`V1` à `V121`) au démarrage et `InitialDataLoader` charge les données initiales de l’aéroport si la base est vide.

### 2. Frontend Angular

```powershell
cd frontend
npm install
npm start
```

Ouvrir [http://localhost:4200](http://localhost:4200). L’état du backend et de la base est consultable sur `http://localhost:8080/api/health`.

## Tests

```powershell
# Backend (JUnit 5 / Mockito / MockMvc)
cd backend && mvn test

# Frontend (Vitest)
cd frontend && npm test -- --watch=false
```

## Organisation du dépôt

```text
backend/       API REST Java / Spring Boot, sécurité JWT, services métiers et migrations Flyway
frontend/      Application Angular 21 (portail public, espace passager, portail staff)
docs/          Documentation technique du projet
```

## Équipe

Projet Web · SUP’COM · 2025–2026  
**Hamza Ben Taghaline** et **Ala Jouili**  
Encadrante : **Dr. Maroua Nouioua**
