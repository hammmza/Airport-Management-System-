# Avancement du projet

> Mis à jour après chaque module. En cas d'arrêt : lire « Où reprendre » en bas de page.

## Plan

| Ordre | Module | Tables (nouvelles ou modifiées) | Pages Angular | Migrations | État |
|---|---|---|---|---|---|
| 0 | B1 Passagers | 18 | 20 | V100 à V103 | Fait (étudiant B) |
| 1a | Connexion (Spring Security + JWT) | utilisateur, permission_app, role_permission | /connexion | V104 | Fait |
| 1b | Protection des routes et des pages | permissions de tous les modules | garde de route, menu selon les permissions | V105 | Fait |
| 2 | A2 Vols et opérations | modele_avion, avion, terminal, porte_embarquement, piste, poste_stationnement_avion, affectation_stationnement_avion, hangar, comptoir_enregistrement, carrousel_bagage, creneau_vol, escale_avion, controle_escale, societe_handling, tache_sol, engin_piste, mouvement_vol, affectation_porte_vol, affectation_comptoir_vol, affectation_carrousel_vol, membre_equipage, equipage_vol (+ vol, compagnie_aerienne modifiées) | vols du jour, compagnies/modèles/avions, vols, pistes et créneaux, portes et postes, infrastructures, assistance au sol, équipages, escales | V106, V107 | Fait |
| 3 | B2 Parking, transports et location | 17 tables | parkings, réservations et sessions, transports et navettes, location | V108, V109 | Fait |
| 4 | B3 Facturation | 14 tables | tableau de bord financier, clients et locaux, contrats et baux, factures (lignes, règlements, avoirs), budgets et dépenses | V110, V111 | Fait |
| 5 | B4 Achats et stocks | 9 tables | entrepôts et articles, stocks et alertes, fournisseurs, commandes et réceptions | V112, V113 | Fait |
| 6 | B5 Fret et communication | 6 tables | expéditions fret, annonces, notifications | V114, V115 | Fait |
| 7 | A1 RH et administration | journal_action, employe, poste_employe, contrat_employe, competence, employe_competence, formation, employe_formation, planning_travail, affectation_planning, pointage, demande_conge, decision_conge, badge_acces, zone_aeroport, autorisation_zone, journal_acces_zone (+ departement modifiée) | tableau de bord RH, utilisateurs et rôles, employés, contrats et compétences, formations, planning et pointage, congés, badges et zones, historiques | V116, V117 | Fait |
| 8 | A3 Maintenance et incidents | 13 tables | équipements, incidents, inspections, maintenance préventive, ordres de travail, interventions et pièces, actions correctives, exercices d'urgence | V118, V119 | Fait |

## Journal

### Module 1a : connexion (commit 2ef1be2)

1. V104 ajoute le mot de passe chiffré (BCrypt) et les tables de permissions, avec 3 rôles et 3 comptes initiaux.
2. `POST /api/auth/login` renvoie un jeton JWT signé ; `GET /api/auth/me` renvoie l'utilisateur connecté.
3. Les mots de passe initiaux viennent de `INITIAL_ACCOUNT_PASSWORD`, la clé des jetons de `JWT_SECRET` (jamais dans un fichier).
4. Angular : page `/connexion`, menu utilisateur, jeton envoyé automatiquement et oublié s'il expire.
5. Toutes les autres routes restaient ouvertes : le module passagers n'a pas changé.

### Module 1b : protection des routes

1. V105 crée les permissions de tous les modules (lire / gérer) et les donne aux rôles concernés.
2. `SecurityConfig.MODULE_RULES` : une ligne par module (préfixe d'URL, permission de lecture, permission de gestion).
3. Les routes passagers, `GET /api/vols` et les annonces publiques restent ouvertes ; le reste exige la bonne permission.
4. Angular : `permissionGuard`, menu filtré selon les permissions, et `CrudPage` générique (liste, filtres, formulaire, actions).
5. Tests : 57 backend, 44 frontend ; toutes les migrations rejouées sur une base vierge.

### Module 2 : vols et opérations

1. V106 crée 23 tables (flotte, infrastructures, affectations, équipages, escales, historique) et complète `vol` et `compagnie_aerienne` ; V107 ajoute les données initiales (dont 4 vols du jour).
2. 26 ressources REST sous `/api/operations` ; les règles (rotation de 45 min, pas de chevauchement de créneaux, capacité, transitions de statut) sont dans les services.
3. Chaque changement de statut, d'horaire ou d'avion est historisé dans `mouvement_vol` avec l'auteur.
4. Angular : 9 entrées de menu (vols du jour avec indicateurs, flotte, vols, pistes, portes, infrastructures, assistance au sol, équipages, escales), toutes en `CrudPage`.
5. Tests : 77 backend, 47 frontend ; migrations rejouées sur base vierge puis appliquées à `airport_db` ; règles vérifiées en HTTP (409, 403).

### Module 3 : parking, transports et location

1. V108 crée les 17 tables (parkings, places, tarifs, réservations, sessions, transporteurs, navettes, demandes, location) ; V109 ajoute les données initiales.
2. Entrées et sorties cohérentes (un véhicule à la fois, capacité, place libre et non réservée) ; frais calculés à la sortie selon le tarif.
3. Pas de chevauchement : réservations de places, courses et demandes (véhicule et conducteur), locations de voitures.
4. Angular : 7 entrées de menu sous `/parking` (entrées/sorties avec indicateurs, réservations, parkings et tarifs, navettes, demandes, transporteurs, location).
5. Tests : 91 backend, 49 frontend ; migrations rejouées sur base vierge puis appliquées à `airport_db`.

### Module 4 : facturation et gestion commerciale

1. V110 crée les 14 tables (locaux, clients, barèmes, contrats, baux, prestations, factures, lignes, règlements, avoirs, ventes des locataires, budgets, lignes, dépenses) ; V111 ajoute les données initiales.
2. Le total d'une facture vient de ses lignes ; la validation donne un numéro et fige la facture ; la correction passe par un avoir.
3. Un règlement a une référence unique, ne dépasse pas le reste dû, et le montant réglé est recalculé (jamais compté deux fois).
4. Angular : 5 entrées de menu sous `/facturation`, dont le tableau de bord financier (facturé, encaissé, créances, retards, budget consommé).
5. Tests : 101 backend, 50 frontend ; parcours complet vérifié en HTTP ; migrations appliquées à `airport_db`.

### Module 5 : achats et stocks

1. V112 crée les 9 tables (entrepôts, fournisseurs, articles, stocks, mouvements, commandes, lignes, réceptions, lignes de réception) ; V113 ajoute les données initiales.
2. Le stock ne change que par des mouvements ; une commande ne change rien, seule une réception (partielle ou complète) ajoute du stock.
3. Jamais plus reçu que le reste à recevoir, jamais de stock négatif ; prix moyen pondéré recalculé à chaque réception.
4. Angular : 4 entrées de menu sous `/stocks` (stocks et alertes avec indicateurs, mouvements, commandes et réceptions, référentiel).
5. Tests : 109 backend, 51 frontend ; migrations appliquées à `airport_db`.

### Module 6 : fret et communication

1. V114 crée les 6 tables (expéditions, historique, tâches de fret, annonces, notifications, destinataires) ; V115 ajoute les données initiales.
2. Cycle de vie du fret historisé ; « contrôlée » seulement après le contrôle de sûreté, chargement seulement sur un vol non parti.
3. Un blocage notifie automatiquement les agents du fret ; les notifications sont remises par rôle, chacun lit les siennes.
4. Angular : menus Fret et Communication, page « Mes notifications » avec une cloche dans la barre du haut, page publique « Annonces ».
5. Tests : 118 backend, 52 frontend ; les « modules à venir » du menu sont tous construits.

### Module 7 : RH et administration

1. V116 crée les 17 tables (employés, postes, contrats, compétences, formations, plannings, pointages, congés, zones, badges, autorisations, journaux) et complète `departement` ; V117 ajoute les données initiales.
2. Contrats sans chevauchement ; congés en jours ouvrés, déduits du solde à l'approbation, refus motivé ; postes de 12 h maximum, jamais pendant un congé.
3. Lecteur de badge enregistré : zone critique = autorisation + habilitation sûreté valide ; chaque passage est journalisé.
4. Administration : comptes (mot de passe BCrypt, jamais renvoyé), rôles et permissions ; chaque écriture de l'API est tracée dans `journal_action`.
5. Tests : 127 backend, 54 frontend ; nouveau type de champ `multiselect` dans `CrudPage` ; migrations appliquées à `airport_db`.

### Module 8 : maintenance et incidents

1. V118 crée les 13 tables (équipements, plans préventifs, catégories, incidents, historique, ordres de travail, interventions, pièces, inspections, constats, actions correctives, exercices, participants) ; V119 ajoute les données initiales.
2. Incident : référence INC-AAAA-NNNNN, cycle déclaré → en cours → résolu → clos historisé ; majeur = équipement en panne, critique = notification aux techniciens ; clôture seulement quand ses ordres sont terminés.
3. Ordre de travail : l'équipement passe en maintenance puis revient en service ; un ordre préventif terminé décale l'échéance du plan ; un technicien n'a jamais deux interventions en même temps.
4. Les pièces utilisées sortent du stock par un mouvement (refus si stock insuffisant) ; une inspection se clôture quand ses constats majeurs ont des actions correctives réalisées.
5. Tests : 135 backend, 55 frontend ; page « Signaler un incident » pour tout agent ayant `INCIDENTS_DECLARER` ; migrations appliquées à `airport_db`.

## Où reprendre

Les 8 modules du plan sont terminés (131 tables du cahier des charges, migrations V1 à V119).
Pistes éventuelles : jours fériés dans le calcul des congés, pagination côté serveur des grandes listes,
tests de bout en bout dans un navigateur.

Outil de vérification : `verify-db.sh` (rejoue les migrations sur une base jetable `airport_scratch`, port 8081).
