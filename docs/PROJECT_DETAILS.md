# Airport Management System

Application web de gestion des services passagers d'un aéroport : réservations, billets, bagages, embarquement et relation client.

- **Équipe (groupe 7)** : Hamza Ben Taghaline (étudiant A) et Ala Jouili (étudiant B).
- **Cours** : Projet Web, SUP'COM, 2025/2026, Dr. Maroua Nouioua.
- **Livrable** : Objectif 4 (finalisation du frontend et optimisation). Le détail est dans la section 5.

Ce document décrit le module de l'étudiant B : passagers, billets, bagages, embarquement et relation client.
Les tables utilisées par la partie de l'étudiant A (vols, compagnies, utilisateurs) sont des versions provisoires,
créées dans `V1__student_a_temporary_tables.sql` pour pouvoir tester ; elles seront remplacées par son travail.

---

## 1. Choix du framework

| Couche | Technologie | Version (lue dans le projet) |
|---|---|---|
| Frontend | Angular, TypeScript | Angular `^21.2.0` (`package.json`), TypeScript `~5.9.2` |
| Backend | Spring Boot, Java | Spring Boot `4.1.0`, Java `21` (`pom.xml`) |
| Base de données | PostgreSQL + Flyway | schéma versionné dans `db/migration` |

**Pourquoi Angular.** L'application contient beaucoup de formulaires et de listes.
Angular fournit des composants autonomes (standalone), un routeur avec chargement différé,
des formulaires réactifs, `HttpClient` et le typage de TypeScript.

**Pourquoi Spring Boot.** Il permet d'écrire une API REST claire.
La validation des données se fait avec Bean Validation (`@NotBlank`, `@Email`…).
Les règles métier sont dans les services. L'accès aux données utilise JPA (Spring Data).

**Pourquoi PostgreSQL et Flyway.** Les données sont très liées entre elles
(passager → réservation → billet → bagage). Les contraintes SQL (`UNIQUE`, `CHECK`, clés étrangères)
garantissent leur cohérence. Flyway crée et versionne le schéma ; Hibernate se contente de le vérifier
(`spring.jpa.hibernate.ddl-auto=validate`).

```
Navigateur → Angular (localhost:4200) → API REST en JSON (localhost:8080/api) → Spring Boot → PostgreSQL (airport_db)
```

## 2. Fonctionnalités développées

### Pages (routes Angular)

Toutes les pages du module sont sous `/passengers` (`features/passengers/passengers.routes.ts`).

| Page | URL | Ce qu'on y fait |
|---|---|---|
| Tableau de bord | `/` | Page d'accueil |
| Passagers | `/passengers` | Lister, rechercher et supprimer des passagers |
| Nouveau passager | `/passengers/nouveau` | Créer un passager |
| Modifier le passager | `/passengers/:id/modifier` | Modifier un passager |
| Réservations | `/passengers/reservations` | Lister et filtrer les réservations |
| Nouvelle réservation | `/passengers/reservations/nouvelle` | Choisir le passager, le vol et la classe |
| Réservation | `/passengers/reservations/:id` | Payer, choisir un siège, s'enregistrer, annuler |
| Bagages | `/passengers/bagages` | Suivre les bagages enregistrés |
| Suivi du bagage | `/passengers/bagages/:id` | Historique et événements d'un bagage |
| Vols et horaires | `/passengers/vols` | Départs à venir |
| Espace passager | `/passengers/espace` | Retrouver son voyage avec la référence et l'email |
| Embarquement | `/passengers/embarquement` | Contrôle de sécurité et embarquement |
| Points de contrôle | `/passengers/points-controle` | Gérer les points de contrôle sécurité |
| Assistance | `/passengers/assistances` | Traiter les demandes d'assistance |
| Avis des passagers | `/passengers/avis` | Consulter les avis |
| Réclamations | `/passengers/reclamations` | Suivre les réclamations |
| Nouvelle réclamation | `/passengers/reclamations/nouvelle` | Déposer une réclamation |
| Réclamation | `/passengers/reclamations/:id` | Changer le statut et répondre |
| Objets trouvés | `/passengers/objets-trouves` | Registre des objets trouvés |
| Objet trouvé | `/passengers/objets-trouves/:id` | Accepter ou refuser une restitution, éliminer |
| Page introuvable | toute autre URL | Page 404 avec un lien vers le tableau de bord |

### Règles métier (services Java)

- **Réservation** : seulement sur un vol `PROGRAMME` ou `RETARDE` qui n'est pas encore parti.
- **Pas de double réservation** : un passager a au plus une réservation active par vol
  (service + index unique `uq_reservation_active_passager_vol`).
- **Pas de surréservation** : le nombre de réservations d'une classe ne dépasse pas le nombre de sièges de cette classe.
- **Paiement enregistré** : aucun vrai paiement. Un paiement accepté confirme la réservation et émet le billet.
  Un paiement refusé est enregistré dans l'historique.
- **Annulation** : impossible si le passager est déjà enregistré.
- **Siège** : il doit appartenir au vol et à la classe réservée, et ne pas être occupé.
  Un siège n'est affecté qu'à un seul billet (contrainte `UNIQUE`). Il ne change plus après l'enregistrement.
- **Enregistrement** : ouvert de 48 h à 45 min avant le départ (`BilletService`).
- **Bagages** : 3 en soute (32 kg max) et 1 en cabine (10 kg max). Les changements de statut sont contrôlés.
- **Embarquement** : il faut un contrôle de sécurité `CONFORME`. Un passager n'embarque qu'une fois.
  Un refus demande un motif.
- **Avis** : seulement après l'embarquement, un seul par voyage, note de 1 à 5.
- **Réclamation** : une réclamation `BAGAGE` doit indiquer le bagage. Une réponse est obligatoire pour la clôturer.
- **Objets trouvés** : un objet est conservé au moins 90 jours avant d'être éliminé.
- **Passager** : email et numéro de passeport uniques. Suppression refusée s'il a un historique.

Les erreurs sont renvoyées dans un format JSON unique (`ApiError`) : 400 (validation), 404 (introuvable),
409 (règle métier non respectée).

### Interface

- **Recherche** : passagers, objets trouvés, espace passager.
- **Filtres** : listes déroulantes de statut ou de catégorie (réservations, bagages, assistance, réclamations, objets…).
- **Notifications** : toasts (`ToastService`). L'intercepteur d'erreurs transforme chaque erreur HTTP en message lisible.
- **Confirmations** : boîte de dialogue avant une suppression, une élimination ou une annulation
  (`ConfirmService`, `confirm-dialog`).
- **Chargement** : lignes grises animées (`skeleton`) dans les listes, message avec spinner dans les pages de détail.
- **Erreurs** : si l'API ne répond pas, la page le dit et propose « Réessayer » (listes) ou « Retour à la liste » (détails).
  Une erreur n'est plus affichée comme une liste vide.
- **Indicateur API** : la barre du haut indique si l'API et la base sont joignables.
- **Transitions** : fondu court entre les pages (View Transitions du routeur Angular), désactivé si le système
  demande moins d'animations (`prefers-reduced-motion`).
- **Responsive** : menu latéral repliable sous 960 px, règles `@media` pour 640 px et moins ;
  les tableaux défilent horizontalement sur téléphone.

### API REST

Le module compte **41 endpoints**, plus `GET /api/health`.
Toutes les URL commencent par `http://localhost:8080/api`.

| Ressource | Endpoints | Exemples |
|---|---|---|
| Passagers | 5 | `GET/POST /passagers`, `GET/PUT/DELETE /passagers/{id}` |
| Réservations et paiement | 5 | `POST /reservations`, `POST /reservations/{id}/paiements`, `POST /reservations/{id}/annulation` |
| Espace passager | 1 | `POST /espace-passager/recherche` |
| Billets | 3 | `GET /billets/{id}`, `PUT /billets/{id}/siege`, `POST /billets/{id}/enregistrement` |
| Sièges | 1 | `GET /vols/{volId}/sieges` |
| Bagages | 4 | `GET /bagages`, `POST /enregistrements/{id}/bagages`, `POST /bagages/{id}/evenements` |
| Points de contrôle | 4 | `GET/POST /points-controle`, `PUT/DELETE /points-controle/{id}` |
| Sécurité et embarquement | 3 | `GET /vols/{volId}/embarquement`, `POST /billets/{id}/controles-securite`, `POST /billets/{id}/embarquement` |
| Assistance | 3 | `GET/POST /assistances`, `PUT /assistances/{id}/statut` |
| Avis | 2 | `GET/POST /avis` |
| Réclamations | 4 | `GET/POST /reclamations`, `GET /reclamations/{id}`, `PUT /reclamations/{id}/statut` |
| Objets trouvés | 6 | `POST /objets-trouves/{id}/demandes`, `POST /objets-trouves/{id}/elimination`, `POST /demandes-restitution/{id}/decision` |

## 3. Étapes de lancement (Windows 11, sans Docker)

### Prérequis

| Outil | Version minimale | Vérifier avec |
|---|---|---|
| Java (JDK) | 21 | `java -version` |
| Maven | 3.9 | `mvn -v` |
| Node.js | 20.19, 22.12 ou 24 | `node -v` |
| npm | 11 (projet configuré avec `npm@11.11.0`) | `npm -v` |
| Angular CLI | 21 | `ng version` |
| PostgreSQL | 16 | `psql --version` |

Le projet n'a pas de wrapper Maven (`mvnw`) : `mvn` doit être installé.

### 1. Créer la base de données

La base s'appelle `airport_db` (voir `application.properties`).

```powershell
psql -U postgres -c "CREATE DATABASE airport_db;"
```

### 2. Définir le mot de passe PostgreSQL

Le backend lit `DB_USERNAME` (par défaut `postgres`) et `DB_PASSWORD`.
**`DB_PASSWORD` est obligatoire** : depuis l'objectif 4, il n'a plus de valeur par défaut dans le code.
Dans la fenêtre PowerShell du backend, avant de le lancer :

```powershell
$env:DB_PASSWORD = "votre_mot_de_passe"
```

Ne jamais écrire le mot de passe dans `application.properties` : ce fichier est versionné.
Sans cette variable, le démarrage échoue avec l'erreur `28P01` (voir « Problèmes fréquents »).

#### Connexion (module de l'étudiant A)

Deux variables facultatives, dans la même fenêtre PowerShell :

```powershell
$env:INITIAL_ACCOUNT_PASSWORD = "choisissez_un_mot_de_passe"   # 8 caractères minimum
$env:JWT_SECRET    = "une_longue_phrase_aleatoire_d_au_moins_32_caracteres"
```

- `INITIAL_ACCOUNT_PASSWORD` : au démarrage, les comptes initiaux qui n'ont pas encore de mot de passe
  reçoivent celui-ci (stocké chiffré avec BCrypt). Comptes : `admin@airport.tn`, `operations@airport.tn`,
  `rh@airport.tn`, `technicien@airport.tn`, `facturation@airport.tn`, `parking@airport.tn`, `stock@airport.tn`.
  Un compte qui a déjà un mot de passe n'est jamais modifié.
- `JWT_SECRET` : clé qui signe les jetons de connexion. Sans elle, une clé temporaire est créée
  et tout le monde est déconnecté à chaque redémarrage du backend.

La page de connexion est http://localhost:4200/connexion. Les pages passagers restent accessibles sans connexion.

**Permissions.** Chaque module a un préfixe d'URL et deux permissions : `X_LIRE` (GET) et `X_GERER`
(POST, PUT, DELETE). La table complète est `MODULE_RULES` dans `SecurityConfig.java`.
Sans jeton : 401 ; jeton sans la permission : 403. Côté Angular, le menu n'affiche que les modules permis,
`permissionGuard` renvoie vers la connexion, et les boutons Modifier/Supprimer sont cachés en lecture seule.

#### Sécurité : le super administrateur (`SUPER_ADMIN`)

Un seul compte a le rôle `SUPER_ADMIN` (migration `V120`). Il est créé ou mis à jour **à chaque démarrage**
à partir de deux variables d'environnement (aucune valeur n'est écrite dans un fichier du projet) :

- `SUPERADMIN_EMAIL` : l'email du super administrateur. Si un compte existe déjà avec cet email, il reçoit
  le rôle ; sinon le compte est créé. Si un autre compte avait `SUPER_ADMIN`, il le perd.
- `SUPERADMIN_PASSWORD` : son mot de passe (8 caractères minimum), stocké haché avec BCrypt. Cette variable
  fait référence : un mot de passe changé dans « Mon compte » redevient celui-ci au redémarrage suivant.

Sans ces variables, le backend démarre normalement et affiche un avertissement
(`ATTENTION : SUPERADMIN_EMAIL et/ou SUPERADMIN_PASSWORD ne sont pas définis`).

```powershell
$env:SUPERADMIN_EMAIL    = "votre_email@exemple.tn"
$env:SUPERADMIN_PASSWORD = "choisissez_un_mot_de_passe_solide"   # 8 caractères minimum
cd backend
mvn spring-boot:run
```

Règles vérifiées par le backend (l'interface cache seulement les boutons) :

- le super administrateur ne peut être ni supprimé, ni désactivé, ni perdre son rôle `SUPER_ADMIN`, par
  personne, même par lui-même ; son email ne change que par `SUPERADMIN_EMAIL` (erreur **409**) ;
- le rôle `SUPER_ADMIN` ne peut pas être donné à un autre compte, ni être créé, modifié ou supprimé (409) ;
- seul le super administrateur crée, modifie, désactive ou supprime un compte `ADMIN`, donne ou retire
  le rôle `ADMIN`, et modifie le rôle `ADMIN` ; un `ADMIN` gère les autres comptes (sinon **403**) ;
- le rôle `SUPER_ADMIN` a toutes les permissions (complétées à chaque démarrage), donc toutes les pages ;
- chaque utilisateur change son mot de passe dans **Mon compte** (`/mon-compte`, ancien mot de passe
  obligatoire) ; le super administrateur réinitialise celui des autres comptes
  (bouton « Réinitialiser le mot de passe », `POST /api/admin/utilisateurs/{id}/mot-de-passe`) ;
- ces actions (faites ou refusées) sont écrites dans `journal_action` avec le type `SECURITE`
  (page Historique > Actions), sans jamais de mot de passe.

### 3. Lancer le backend

```powershell
cd backend
mvn spring-boot:run
```

Au premier démarrage, Flyway crée les tables et insère les données initiales.
Vérification : ouvrir http://localhost:8080/api/health

### 4. Lancer le frontend

Dans une deuxième fenêtre PowerShell :

```powershell
cd frontend
npm install
ng serve
```

Ouvrir http://localhost:4200

#### Mode développement ou mode production

| Quand | Commande | Pourquoi |
|---|---|---|
| Pendant que vous codez | `ng serve` | Le site se recharge tout seul à chaque modification. Il est plus lent, mais pratique. |
| Pour une initial, la présentation ou une mesure | `ng build` puis `npx http-server dist/frontend/browser -p 4200` | Le code est compressé et optimisé : c'est la version mesurée à 98 sur Lighthouse. |

- Le port 4200 est obligatoire : c'est le seul autorisé par le backend (CORS).
- Après chaque modification du code, refaire `ng build`, sinon c'est l'ancienne version qui s'affiche.

### 5. Lancer les tests

```powershell
cd frontend
ng test --watch=false
```

```powershell
cd backend
mvn test
```

Le frontend utilise Vitest (11 fichiers `.spec.ts`, 23 tests). Le backend utilise JUnit 5 et Mockito
(7 classes de test, 28 tests). Résultats obtenus le 18/11/2026 : tous les tests passent.

Mise en forme du code frontend (Prettier) :

```powershell
cd frontend
npm run format:check
```

### Problèmes fréquents

| Symptôme | Cause | Solution |
|---|---|---|
| Erreur `28P01` (« password authentication failed ») | Mauvais mot de passe PostgreSQL, ou `DB_PASSWORD` non défini dans cette fenêtre | Redéfinir `$env:DB_PASSWORD`, puis relancer |
| `Port 8080 was already in use` | Un autre backend tourne déjà | Fermer l'autre fenêtre ou arrêter le processus qui utilise le port 8080 |
| « API injoignable » dans la barre du haut, toast « Impossible de joindre le serveur » | Backend arrêté | Lancer le backend (étape 3) et recharger la page |
| Erreur CORS dans la console du navigateur | Frontend ouvert sur un autre port que 4200 | Le backend n'accepte que `http://localhost:4200` (`app.cors.allowed-origins`) |
| « API injoignable » alors que le backend tourne | Site ouvert avec `http://127.0.0.1:4200` (adresse affichée par `http-server`) | Ouvrir `http://localhost:4200` : pour le navigateur, ce sont deux origines différentes |

## 4. Organisation du code

```
airport/
├── backend/                         API Spring Boot
│   └── src/main/
│       ├── java/com/airport/
│       │   ├── common/              code partagé : CORS, horloge, santé de l'API, erreurs JSON, générateur de codes
│       │   ├── passengers/          module de l'étudiant B
│       │   │   ├── entity/          entités JPA et énumérations de statuts
│       │   │   ├── repository/      accès aux données (Spring Data JPA)
│       │   │   ├── dto/             objets de requête et de réponse, avec validation
│       │   │   ├── service/         règles métier
│       │   │   └── controller/      endpoints REST
│       │   └── auth/ rh/ operations/   versions provisoires de la partie de l'étudiant A
│       └── resources/
│           ├── application.properties   configuration (port, base, CORS)
│           └── db/migration/            scripts Flyway (V1–V2 provisoires, V100–V103 module passagers)
└── frontend/                        application Angular
    └── src/app/
        ├── core/                    services globaux : config API, intercepteurs, mise en page, toasts, confirmations
        ├── shared/                  composants réutilisables (en-tête de page, messages d'état, skeleton, toasts, dialogue) et pipes
        └── features/
            ├── home/                tableau de bord
            ├── not-found/           page 404
            └── passengers/          module passagers : pages, services HTTP, modèles, plan de cabine
```

Angular n'a pas de dossier `/hooks` (notion React). La logique partagée est dans des services,
et les fichiers statiques sont dans `frontend/public/` (convention Angular, à la place de `/assets`).

## 5. Objectif 4 : finalisation et optimisation

### Ce qui a été fait

| Consigne | Réalisation |
|---|---|
| Toutes les pages, routing complet | 20 pages du module passagers et le tableau de bord, chargés à la demande. Nouvelle page 404 : avant, une URL inconnue renvoyait au tableau de bord sans explication. |
| Composants réutilisables | Nouveau composant `skeleton`. `state-message` est maintenant utilisé par toutes les listes et les pages de détail. `confirm-dialog` remplace les 4 `confirm()` du navigateur. |
| Données dynamiques | API Spring Boot réelle (pas de mock) : affichage, création et mise à jour. |
| États de chargement | Skeleton dans 8 listes, spinner dans les détails. Nouvel état d'erreur : avant, une page de détail restait bloquée sur « Chargement… » si l'API répondait 404, et une liste en erreur affichait « Aucun… ». |
| Animations | Fondu entre les pages, skeleton animé, toasts. Tout est coupé si `prefers-reduced-motion` est activé. |
| Responsive | 21 pages contrôlées à 375, 768 et 1280 px dans Chrome (63 vérifications) : aucun débordement horizontal après correction de la grille `.detail-grid`. |
| Accessibilité | Contrastes corrigés (voir ci-dessous). Les sièges du plan de cabine sont annoncés par les lecteurs d'écran (« Siège 12A, libre »). Les étoiles sont lues « 4 sur 5 ». Les 12 tableaux ont un titre (`caption`). Toutes les pages ont un titre `h1`. Tous les champs de formulaire ont un label. |
| Performance | Lazy loading de toutes les pages (déjà en place). Bundle initial mesuré, voir ci-dessous. |
| Code propre | Prettier appliqué à tout `src/`. TypeScript refuse désormais les imports et variables inutilisés (`noUnusedLocals`, `noUnusedParameters`). Aucun `console.log` ni `TODO`. |
| Sécurité | Le mot de passe par défaut de la base a été retiré de `application.properties`. |

### Contrastes (formule WCAG 2.1, calculés)

| Couleur | Avant | Après | Seuil AA (texte) |
|---|---|---|---|
| Texte des placeholders | `#8693a3` : 3,13:1 | `#687484` : 4,75:1 | 4,5:1 |
| Lien au survol | `#2e8bd8` : 3,62:1 | `#1f6fb2` : 5,28:1 | 4,5:1 |
| Texte secondaire `#5b6878` | 5,68:1 | inchangé | 4,5:1 |

### Mesures (build de production, Chrome, machine locale, sans limitation réseau)

| Mesure | Valeur |
|---|---|
| JS initial (`ng build`) | 325,41 kB bruts, 93,35 kB transférés (estimation Angular) |
| Contenu du JS initial | Angular core 128,7 kB, router 75,7 kB, common 42,1 kB, code de l'application 29,3 kB |
| First Contentful Paint | 172 à 188 ms selon la page |
| Largest Contentful Paint | 260 à 288 ms selon la page |
| Cumulative Layout Shift | 0,000 à 0,011 |

Ces valeurs viennent des API de performance du navigateur (médiane de 3 chargements).

### Scores Lighthouse

Mesuré avec Lighthouse (mode mobile) sur la version de production : Performance 98, Accessibilité 100,
Bonnes pratiques 100, SEO 90.

| Version | Commande | Performance | Accessibilité | Bonnes pratiques | SEO |
|---|---|---|---|---|---|
| Serveur de développement | `ng serve` | 77 | 100 | 100 | 90 |
| Production | `ng build` + `http-server` | **98** | 100 | 100 | 90 |

Mesures du 20/11/2026, page d'accueil `http://localhost:4200/`.
La différence de performance vient du mode de construction : `ng serve` envoie du code non compressé,
avec les outils de débogage, alors que `ng build` l'optimise (minification, suppression du code inutile,
fichiers plus petits).

Le seul point SEO en échec était « Document does not have a meta description ».
Une balise `<meta name="description">` a été ajoutée ensuite dans `frontend/src/index.html`.

Captures de la mesure en production :

- [Scores](capture/lighthouse-production-scores.png)
- [Métriques : FCP 0,8 s, LCP 1,0 s, TBT 10 ms, CLS 0,004, Speed Index 0,8 s](capture/lighthouse-production-metriques.png)
- [Accessibilité](capture/lighthouse-production-accessibilite.png)
- [Bonnes pratiques](capture/lighthouse-production-bonnes-pratiques.png)
- [SEO avant l'ajout de la meta description](capture/lighthouse-production-seo-avant.png)

### Limites connues

- `ng build` affiche un avertissement : `layout.css` fait 4,47 kB pour un budget conseillé de 4 kB.
  Toutes ses règles sont utilisées ; le budget n'a pas été modifié.
- La police Inter est chargée depuis Google Fonts (47,4 kB) : le site a besoin d'Internet pour cette police.
  Sans connexion, la police de secours (Segoe UI) est utilisée.
- ESLint n'est pas installé ; la qualité du code repose sur Prettier et TypeScript en mode strict.

## 6. Modules de la partie A et nouveaux modules (extension du projet)

Le cahier des charges complet est dans `docs/cahier-des-charges.md`, l'avancement dans `docs/avancement.md`
et les décisions d’architecture dans `docs/decisions.md`.

Ces modules sont réservés au personnel : il faut se connecter (`/connexion`) avec un compte qui a la permission.
Ils reposent sur un socle générique : `CrudService` / `CrudController` côté Java, `CrudPage` côté Angular
(une page = un objet de configuration : colonnes, champs, filtres, actions).

### Vols et opérations (`/operations`, permissions `VOLS_LIRE` / `VOLS_GERER`)

| Page | URL | Contenu |
|---|---|---|
| Vols du jour | `/operations/vols-du-jour` | Indicateurs du jour, vols du jour, changement de statut, historique |
| Vols et horaires | `/operations/vols` | Création et modification des vols, historique des mouvements |
| Flotte | `/operations/flotte` | Compagnies, modèles d'avion, avions |
| Pistes et créneaux | `/operations/pistes` | Créneaux de décollage et d'atterrissage, pistes |
| Portes et stationnement | `/operations/portes` | Affectation des portes, portes, stationnement des avions, postes |
| Infrastructures | `/operations/infrastructures` | Terminaux, comptoirs, carrousels, hangars (et leurs affectations) |
| Assistance au sol | `/operations/assistance-sol` | Tâches au sol, sociétés de handling, engins de piste |
| Équipages | `/operations/equipages` | Équipages des vols, membres d'équipage |
| Escales | `/operations/escales` | Escales des avions et contrôles d'escale |

**Règles :** horaires cohérents (arrivée après le départ, 20 h maximum) ; un avion doit rester au moins
45 min au sol entre deux vols ; il doit être en service, appartenir à la compagnie et avoir assez de sièges ;
une porte, un comptoir, un carrousel, un poste de stationnement ou une piste n'a jamais deux créneaux qui se
chevauchent ; un hangar ne dépasse pas sa capacité ; un engin ne fait pas deux tâches à la fois ; un membre
d'équipage ne vole pas sur deux vols en même temps ; les statuts suivent des transitions autorisées et sont
historisés (`mouvement_vol`) ; un vol avec des réservations ne se supprime pas.

**API :** 26 ressources sous `/api/operations` (CRUD standard + `POST /{id}/statut` pour les vols, escales
et tâches, `GET /tableau-de-bord`, `GET /mouvements`). `GET /api/vols` reste public et inchangé pour le module
passagers. Migrations : `V106` (schéma, 23 tables + 2 tables complétées) et `V107` (données initiales).

### Parking, transports et location (`/parking`, permissions `PARKING_LIRE` / `PARKING_GERER`)

| Page | URL | Contenu |
|---|---|---|
| Entrées et sorties | `/parking/entrees-sorties` | Indicateurs, véhicules garés, entrée (ticket), sortie avec calcul des frais |
| Réservations de places | `/parking/reservations` | Réserver une place, annuler |
| Parkings et tarifs | `/parking/parkings` | Parkings (occupation), places numérotées, tarifs |
| Navettes | `/parking/navettes` | Courses, réservations, lignes, arrêts des lignes, arrêts |
| Demandes de transport | `/parking/demandes` | Accepter (véhicule + conducteur), refuser, terminer |
| Transporteurs | `/parking/transporteurs` | Véhicules, conducteurs, prestataires |
| Location de véhicules | `/parking/location` | Locations, véhicules, clients |

**Règles :** une place n'est jamais réservée sur des périodes qui se chevauchent ; un véhicule n'entre pas
deux fois, le parking n'est pas dépassé, une place occupée ou réservée par un autre est refusée, la sortie est
après l'entrée et n'a lieu qu'une fois ; frais = franchise gratuite, puis prix par heure commencée, plafonné par
jour (`FraisStationnement`, simulation aussi via `GET /api/parking/simulation`) ; un véhicule ou un conducteur ne
fait pas deux courses (navettes et demandes acceptées) qui se chevauchent ; une navette n'a pas plus de passagers
que de places ; une voiture de location n'est pas louée deux fois sur la même période, permis de plus de 2 ans.

**API :** `/api/parking` (6 ressources), `/api/transports` (9), `/api/location` (3). Migrations : `V108` (17 tables) et `V109` (données).

### Facturation et gestion commerciale (`/facturation`, permissions `FACTURATION_LIRE` / `FACTURATION_GERER`)

| Page | URL | Contenu |
|---|---|---|
| Factures et tableau de bord | `/facturation/factures` | Indicateurs financiers ; factures (valider, encaisser, avoir) ; lignes ; règlements ; avoirs |
| Prestations à facturer | `/facturation/prestations` | Redevances et services en attente ; « Facturer le client » crée un brouillon |
| Clients, contrats et baux | `/facturation/commercial` | Clients, contrats, baux, locaux, ventes des locataires (redevance variable) |
| Barèmes tarifaires | `/facturation/baremes` | Prix unitaires et TVA |
| Budgets et dépenses | `/facturation/budgets` | Budgets par département et année, lignes, dépenses |

**Règles :** le total d'une facture est toujours la somme de ses lignes ; une facture validée reçoit un numéro
(`FA-AAAA-NNNNN`) et ne se modifie plus, la correction passe par un avoir (`AV-AAAA-NNNNN`) ; un règlement a une
référence unique, ne dépasse pas le reste dû, et le montant réglé est recalculé comme une somme (jamais compté
deux fois) ; le statut suit le reste dû ; un local n'est pas loué deux fois sur la même période ; les lignes
d'un budget ne dépassent pas le montant alloué, une dépense ne dépasse pas le reste de sa ligne.

**API :** 14 ressources sous `/api/facturation` + `POST /factures/{id}/validation`, `/reglements`, `/avoirs`,
`POST /factures/generation`, `GET /tableau-de-bord`. Migrations : `V110` (14 tables) et `V111` (données).

### Achats et stocks (`/stocks`, permissions `STOCKS_LIRE` / `STOCKS_GERER`)

| Page | URL | Contenu |
|---|---|---|
| Stocks et alertes | `/stocks/etat` | Indicateurs, stock par entrepôt (quantité, valeur), articles sous le seuil d'alerte |
| Mouvements de stock | `/stocks/mouvements` | Historique ; sortie, inventaire (écart), transfert entre entrepôts |
| Commandes et réceptions | `/stocks/achats` | Commandes (envoyer, tout réceptionner, annuler), lignes (réception partielle), réceptions |
| Articles et fournisseurs | `/stocks/referentiel` | Articles (seuil, prix moyen), entrepôts, fournisseurs |

**Règles :** les quantités en stock ne changent que par des mouvements enregistrés ; une commande ne change
rien, seule une réception (partielle ou complète, jamais plus que le reste à recevoir) ajoute du stock ; le stock
ne devient jamais négatif ; alerte quand le stock total d'un article est au seuil ou en dessous ; prix moyen
pondéré recalculé à chaque réception.

**API :** `/api/stocks` (entrepôts, fournisseurs, articles, commandes, lignes de commande, stocks, mouvements,
réceptions, tableau de bord). Migrations : `V112` (9 tables) et `V113` (données).

### Fret et communication (`/fret` : `FRET_LIRE` / `FRET_GERER` ; `/communication` : `COMMUNICATION_GERER`)

| Page | URL | Contenu |
|---|---|---|
| Expéditions | `/fret/expeditions` | Indicateurs fret ; expéditions (LTA), changement de statut |
| Tâches de fret | `/fret/taches` | Contrôle de sûreté, pesée, douane, chargement… |
| Suivi des expéditions | `/fret/suivi` | Historique des statuts (lieu, auteur) |
| Annonces aéroport | `/communication/annonces` | Annonces publiques avec période de diffusion |
| Notifications envoyées | `/communication/notifications` | Envoi à un rôle ou à tous, taux de lecture |
| Mes notifications | `/notifications` | Tout utilisateur connecté (cloche dans la barre du haut) |
| Annonces (public) | `/annonces` | Annonces en cours, sans connexion |

**Règles :** LTA unique (`999-99999999`) ; marchandise dangereuse = déclaration obligatoire ; cycle
RECUE → CONTROLEE → CHARGEE → EN_TRANSIT → ARRIVEE → LIVREE (BLOQUEE possible), historisé ; « contrôlée »
seulement après le contrôle de sûreté ; chargée seulement sur un vol pas encore parti ; un blocage exige un
motif et notifie les agents du fret. Une notification est remise à chaque utilisateur actif du rôle visé ;
chacun ne lit que les siennes.

**API :** `/api/fret` et `/api/communication` (dont `GET /annonces/actives` public et `/mes-notifications`).
Migrations : `V114` (6 tables) et `V115` (données).

### RH et administration (`/rh` : `RH_LIRE` / `RH_GERER` ; `/admin` : `UTILISATEURS_GERER` ; `/journal` : `JOURNAL_LIRE`)

| Page | URL | Contenu |
|---|---|---|
| Personnel | `/rh/personnel` | Indicateurs RH ; employés, contrats, départements, postes |
| Compétences et formations | `/rh/formations` | Habilitations (expiration), formations, inscriptions, référentiel |
| Plannings | `/rh/plannings` | Plannings par département, postes de travail |
| Pointages | `/rh/pointages` | Entrées et sorties du jour, retard calculé |
| Congés | `/rh/conges` | Demandes (décider, annuler), historique des décisions |
| Badges et accès | `/rh/acces` | Lecteur de badge enregistré, badges, autorisations de zone, zones |
| Comptes utilisateurs | `/admin/utilisateurs` | Comptes, rôles (choix multiple), mot de passe |
| Rôles et permissions | `/admin/roles` | Rôles et leurs permissions |
| Historique | `/journal/actions`, `/journal/acces` | Écritures faites dans l'application ; passages aux portes |

**Règles :** deux contrats d'un employé ne se chevauchent pas, seul un CDI est sans fin ; congés comptés en jours
ouvrés, sans chevauchement, congé annuel limité au solde et déduit à l'approbation, refus motivé ; un poste dure
12 h au plus, ne chevauche pas un autre poste ni un congé approuvé ; un seul pointage ouvert par employé ; un seul
badge actif par employé ; zone critique = autorisation + habilitation sûreté valide ; chaque passage est
journalisé ; mots de passe chiffrés (BCrypt), jamais renvoyés ; chaque écriture de l'API est tracée.

**API :** `/api/rh` (15 ressources + `POST /conges/{id}/decision`, `/annulation`, `POST /pointages/{id}/sortie`,
`POST /acces/controle`, `GET /tableau-de-bord`) et `/api/admin` (utilisateurs, rôles, permissions, journaux).
Migrations : `V116` (17 tables) et `V117` (données).

### Maintenance et incidents (`/maintenance` : `MAINTENANCE_LIRE` / `MAINTENANCE_GERER` ; `/incidents` : `INCIDENTS_LIRE` / `INCIDENTS_GERER`)

| Page | URL | Contenu |
|---|---|---|
| Équipements et préventif | `/maintenance/equipements` | Indicateurs maintenance ; inventaire des équipements ; plans préventifs (génération des ordres) |
| Ordres de travail | `/maintenance/ordres` | Ordres (statut), interventions des techniciens, pièces sorties du stock |
| Inspections | `/maintenance/inspections` | Inspections (réalisée, clôturée), constats, actions correctives |
| Exercices d'urgence | `/maintenance/exercices` | Exercices (bilan), participants et présence |
| Incidents | `/incidents/liste` | Indicateurs incidents ; traitement (statut, commentaire), historique, catégories |
| Signaler un incident | `/signalement` | Tout agent ayant `INCIDENTS_DECLARER` : déclarer et suivre ses incidents |

**Règles :** incident référencé `INC-AAAA-NNNNN`, cycle déclaré → en cours → résolu → clos (réouverture et
annulation motivées), chaque étape historisée ; un incident majeur met l'équipement en panne, un critique prévient
les techniciens ; clôture seulement quand ses ordres sont terminés. Ordre `OT-AAAA-NNNNN` : un préventif vient d'un
plan du même équipement ; en cours = équipement en maintenance, terminé (interventions finies) = de nouveau en
service et prochaine échéance du plan recalculée. Un technicien n'a pas deux interventions simultanées. Les pièces
sortent du stock par un mouvement (refusé si le stock manque). Une inspection se clôture avec une conclusion et des
actions correctives réalisées pour chaque constat majeur ou critique. Le bilan d'un exercice exige l'exercice
passé et des participants.

**API :** `/api/maintenance` (équipements, plans + `POST /generation`, ordres, interventions, pièces, inspections,
constats, actions correctives, exercices + `POST /{id}/bilan`, participants, personnel, tableau de bord) et
`/api/incidents` (CRUD, `POST /{id}/statut`, `POST /{id}/commentaires`, `GET /actions`, `/categories`,
`/mes-declarations`, `/tableau-de-bord`). Migrations : `V118` (13 tables) et `V119` (données).
