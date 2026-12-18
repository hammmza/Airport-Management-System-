# DJE Airport

**Plateforme de gestion aéroportuaire — Djerba–Zarzis**

Une application web de démonstration qui réunit le portail voyageur et le centre de contrôle des opérations. Angular, Spring Boot et PostgreSQL assurent respectivement l’interface, les services métier et le stockage.

![Accueil DJE Airport](docs/home-preview.png)

## Découvrir la démonstration

[▶ Voir la nouvelle vidéo de démonstration · 47 secondes](docs/DJE-Airport-demo-pro.mp4)

La vidéo présente le portail, les vols, la réservation et le tableau de bord du personnel. Une trace HTTP/SQL montre une modification de statut dans PostgreSQL et son affichage dans Angular. Cette séquence utilise un adaptateur Node.js de démonstration isolé. L’architecture applicative cible reste Spring Boot et PostgreSQL. Le tableau de bord du personnel utilise des données simulées.

## Aperçus

| Tableau des vols | Réservation |
| --- | --- |
| ![Tableau des vols](docs/flights-preview.png) | ![Réservation](docs/booking-preview.png) |
| **Centre des opérations** | **Accueil** |
| ![Centre des opérations](docs/staff-preview.png) | ![Accueil](docs/home-preview.png) |

## Fonctionnalités

- **Voyageurs** — recherche de vols, horaires, services, réservation de démonstration et consultation d’une réservation.
- **Espace passager** — suivi des voyages, enregistrement et bagages selon les droits du compte.
- **Personnel** — tableau de bord des opérations, gestion des vols et des services selon les permissions.
- **Administration** — utilisateurs, rôles, notifications et contenu du portail.
- **Interface** — français, anglais et arabe avec prise en charge de la lecture de droite à gauche.

## Architecture

```text
Navigateur → Angular → API REST Spring Boot → JPA / Hibernate → PostgreSQL
                           │
                     Spring Security / JWT
                           │
                     Flyway · migrations SQL
```

Les échanges utilisent JSON. Les paiements sont simulés. Le mode de secours de l’interface est disponible en développement lorsque l’API est inaccessible. La compilation de production exige une API réelle.

## Démarrage local

### Prérequis

Node.js compatible avec Angular 21, Java 21, Maven et PostgreSQL.

### 1. Base et backend

Créer une base PostgreSQL nommée `airport_db`, puis lancer depuis PowerShell à la racine du dépôt.

```powershell
cd backend
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<mot-de-passe-postgresql>"
$env:JWT_SECRET = "<secret-aleatoire-de-32-octets-minimum>"
mvn spring-boot:run
```

Flyway applique les migrations au démarrage. Les variables `DEMO_PASSWORD`, `SUPERADMIN_EMAIL` et `SUPERADMIN_PASSWORD` permettent de configurer les comptes selon l’environnement. Ne pas publier de secrets. Pour une installation de production, désactiver les données de démonstration avec `DEMO_SEED_ENABLED=false`.

### 2. Interface

Dans un second terminal, depuis la racine du dépôt.

```powershell
cd frontend
npm ci
npm start
```

Ouvrir [http://localhost:4200](http://localhost:4200). L’API est configurée sur `http://localhost:8080/api`. Vérifier [l’état de l’API](http://localhost:8080/api/health) après le démarrage du backend.

## Vérifications

```powershell
cd frontend
npm run build
npm test -- --watch=false
```

Depuis le dossier `backend`, exécuter `mvn test` pour les tests Java. Les tests nécessitant PostgreSQL doivent disposer d’une base adaptée.

## Organisation du dépôt

```text
backend/       API Java, services, sécurité et migrations Flyway
frontend/      Application Angular et ressources visuelles
docs/          Vidéo, captures, architecture et documentation du projet
```

- [Guide Windows](Guide_demarrage_Airport_Windows.txt)
- [Correspondance frontend / API](docs/FRONTEND_API_MAPPING.md)
- [Sources des photographies](docs/IMAGE_SOURCES.md)
- [Scénario de démonstration](docs/DEMO_VIDEO_SCRIPT.md)
- [Captures de la nouvelle démonstration](docs/demo-visuals/) · [Script de montage](docs/render_demo_pro.py)
- [Documentation détaillée du projet](docs/PROJECT_DETAILS.md)

## Équipe

Projet Web · SUP’COM · 2025–2026  
Hamza Ben Taghaline et Ala Jouili

Cette plateforme est un prototype conceptuel. Elle ne constitue pas le site officiel de l’OACA.
