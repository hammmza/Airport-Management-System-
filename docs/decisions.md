# Décisions prises en autonomie

Chaque décision : le point ambigu, le choix, la raison.

## Général

- **Numérotation des migrations.** V104 = connexion, puis V105, V106… dans l'ordre des modules.
  Chaque module a une migration de schéma et une migration de données de démonstration (comme V100/V101).
- **Routes passagers ouvertes.** Les endpoints et pages du module passagers (étudiant B) restent accessibles
  sans connexion. Raison : ne rien casser de ce qui marche (pages, tests, démonstration). Les nouveaux modules
  exigent une connexion et des permissions. Les protéger plus tard = une ligne dans `SecurityConfig`.
- **Permissions vérifiées par URL.** Chaque module a un préfixe d'URL (`/api/operations/**`, `/api/parking/**`…)
  et deux permissions : `X_LIRE` pour GET, `X_GERER` pour POST/PUT/DELETE. Les règles sont toutes dans
  `SecurityConfig`, au même endroit, plutôt que dispersées en `@PreAuthorize`.
- **`GET /api/vols` reste public.** Le module passagers (réservation, tableau des départs) l'utilise sans connexion.
  Les écritures sur les vols passent par `/api/operations/vols` (permission `VOLS_GERER`).
- **CRUD générique.** Beaucoup de tables sont des listes de référence (terminaux, fournisseurs…). Backend :
  classes de base `CrudService` / `CrudController` ; frontend : un composant `CrudPage` configuré par module
  (colonnes, champs, filtres, actions). Les écrans métier (vols du jour, factures, réceptions…) ont des actions
  ou des pages dédiées.
- **Lombok pour les nouvelles entités.** `@Getter @Setter` évite des milliers de lignes de getters/setters.
  Les entités existantes ne sont pas réécrites.
- **DTO regroupés.** Pour les nouveaux modules, les records de requête et de réponse d'un même domaine sont
  regroupés dans une classe (`FlotteDto.CompagnieRequest`, `FlotteDto.CompagnieResponse`…), au lieu d'un
  fichier par record.
- **Contrôleurs simples générés** à partir d'un même modèle (classe de 20 lignes qui hérite de `CrudController`).
- **Mot de passe de démonstration.** Il n'est écrit nulle part : il vient de `DEMO_PASSWORD` au démarrage.

## Module 2 : vols et opérations

- **Fenêtres par défaut des affectations** (si début/fin sont laissés vides) : porte = 60 min avant le départ
  jusqu'au départ ; comptoir = de 3 h à 45 min avant le départ ; carrousel = de l'arrivée à 45 min après ;
  créneau de piste = 5 min (au départ, ou avant l'arrivée).
- **Vols incompatibles pour un avion** : moins de 45 min au sol entre deux vols non annulés.
- **Créneaux qui se touchent** (fin de l'un = début de l'autre) ne se chevauchent pas.
- **Tables d'équipage** (`membre_equipage`, `equipage_vol`) placées dans le module opérations, car la page
  « équipages » y est demandée. Tables ajoutées pour les « affectations et historiques » : `affectation_porte_vol`,
  `affectation_comptoir_vol`, `affectation_carrousel_vol`, `affectation_hangar`, `equipage_vol`.
- **Capacité d'un vol** : modifiable tant que le module passagers n'a pas généré les sièges du vol.
- **Filtres des listes faits en mémoire** (après lecture de la table) : volumes faibles dans ce projet,
  code plus simple qu'une requête par combinaison de filtres.
- **Les listes déroulantes d'un formulaire** sont chargées à l'ouverture du formulaire, pas à l'affichage
  de la page (un utilisateur en lecture seule ne les télécharge jamais).

## Module 3 : parking, transports et location

- **Frais de stationnement** : franchise gratuite, puis chaque heure commencée est due, plafond par jour ; un seul
  tarif valable par parking et par date (périodes de tarif sans chevauchement).
- **Entrée avec réservation** : autorisée jusqu'à 1 h avant le début réservé ; la réservation passe à TERMINEE à la sortie.
- **Courses incompatibles** : une course de navette et une demande de transport acceptée comptent toutes les deux
  (durée d'une demande = durée estimée, 60 min par défaut). Véhicule et conducteur du même prestataire.
- **Location** : permis depuis au moins 2 ans ; prix = nombre de jours commencés × tarif journalier (minimum 1 jour).
- **Petites classes regroupées** : les services et contrôleurs des tables de référence sont des classes statiques
  imbriquées (`TransportReferentielServices`, `ParkingControllers`) ; Spring les détecte comme des classes normales.

## Module 4 : facturation

- **Numéro de facture** donné à la validation seulement (un brouillon n'a pas de numéro) : `FA-année-numéro`.
- **Statut d'une facture validée** calculé depuis le reste dû : PAYEE si tout est réglé, ANNULEE si les avoirs
  couvrent tout sans paiement, PAYEE_PARTIELLEMENT s'il y a des paiements, sinon VALIDEE.
- **Règlements et avoirs immuables** : ni modification ni suppression (traçabilité comptable).
- **Redevance variable** des locataires : CA déclaré × pourcentage du bail, facturable en brouillon (TVA 19 %).
- **Liste des départements** exposée en lecture dans le module facturation (`/api/facturation/departements`),
  pour ne pas exiger la permission RH pour saisir un budget.

## Module 5 : achats et stocks

- **Mouvements signés** : + pour une entrée, - pour une sortie ; `stock_entrepot` est mis à jour dans la même
  transaction que le mouvement (un seul service le modifie : `MouvementStockService`).
- **Pas d'entrée manuelle** : une entrée se fait par la réception d'une commande ; l'inventaire enregistre l'écart
  entre la quantité comptée et le stock.
- **Réception partielle** : depuis une ligne de commande (quantité choisie) ; **réception complète** : depuis la
  commande (tout le reste à recevoir).
- **Alerte de stock** : calculée sur le stock total de l'article (tous entrepôts) comparé à son seuil.
- **Prix moyen pondéré** : (stock × ancien prix + quantité reçue × prix de la commande) / nouveau stock.

## Module 6 : fret et communication

- **Tâches automatiques** : une expédition reçue crée ses tâches « contrôle de sûreté » et « pesée » (échéance + 4 h).
- **Blocage** : motif obligatoire ; une notification est envoyée au rôle AGENT_FRET (aucune si personne n'a ce rôle).
- **Annonces publiques** : `GET /api/communication/annonces/actives` sans connexion, triées par priorité.
- **Notifications** : une ligne par destinataire (lue / non lue) ; une notification envoyée ne se modifie pas.
- **Cloche** : le nombre de notifications non lues est recompté à chaque changement de page.

## Module 7 : RH et administration

- **Jours de congé** : jours ouvrés du lundi au vendredi (les jours fériés ne sont pas gérés) ; seul le congé
  annuel consomme le solde, déduit à l'approbation et recrédité si le congé est annulé avant de commencer.
- **Retard au pointage** : minutes entre le début du premier poste du jour et l'entrée (0 sans poste prévu).
- **Habilitation sûreté** : toute compétence de catégorie SURETE valide le jour du passage ; exigée pour
  autoriser un badge sur une zone critique, et vérifiée de nouveau à chaque passage.
- **Zone publique** : un badge actif et non expiré suffit (pas d'autorisation à créer).
- **Lecteur de badge** : simulé par `POST /api/rh/acces/controle` ; un badge inconnu est aussi journalisé.
- **Journal d'audit** : un intercepteur Spring MVC enregistre chaque POST/PUT/PATCH/DELETE sous `/api/**`
  (sauf `/api/auth`) avec l'utilisateur, le chemin et le code HTTP, jamais le corps (mots de passe). Les 500
  dernières lignes sont affichées.
- **Comptes** : un administrateur ne peut ni désactiver ni supprimer son propre compte ; le rôle ADMIN ne se
  renomme ni ne se supprime ; un mot de passe vide à la modification le laisse inchangé.
- **Choix multiples** (rôles, permissions) : `<select multiple>` natif, ajouté au `CrudPage` (type `multiselect`).

## Module 8 : maintenance et incidents

- **Séparation des URL** : `/api/maintenance` (permissions MAINTENANCE_*) et `/api/incidents` (INCIDENTS_*),
  comme prévu par les règles de sécurité posées au module 1.
- **Déclarants** : avec INCIDENTS_DECLARER seul, on lit les catégories et ses propres déclarations
  (`/api/incidents/mes-declarations`), on déclare, mais on ne voit ni ne traite les incidents des autres.
- **Gravité** : celle de la catégorie si le déclarant n'en choisit pas ; un incident majeur ou critique sur un
  équipement en service le met EN_PANNE ; un critique notifie le rôle TECHNICIEN (module communication).
- **Délai** : un incident est « hors délai » s'il est encore ouvert après le délai de résolution de sa catégorie.
- **Un incident ne se supprime pas** : il s'annule (motif obligatoire) pour garder l'historique.
- **Statut de l'équipement** : EN_MAINTENANCE pendant un ordre en cours ; EN_SERVICE à la fin s'il n'y a pas
  d'autre ordre en cours ; EN_PANNE si l'ordre en cours est annulé.
- **Génération préventive** : manuelle (`POST /api/maintenance/plans/generation`) plutôt qu'automatique (pas de
  tâche planifiée) ; un seul ordre ouvert par plan.
- **Pièces** : sortie de stock immédiate via `MouvementStockService` (même règle que le module stocks) ; une pièce
  sortie ne se modifie ni ne se supprime (correction par un inventaire).
- **Personnel** : `GET /api/maintenance/personnel` donne les employés actifs (nom, département seulement) pour
  choisir un technicien ou un participant sans ouvrir les données RH.
