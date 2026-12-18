# Cahier des charges : Airport Management System (131 tables)

> Référence pour toute la suite du projet. À relire au début de chaque session.

## A1. Administration, utilisateurs et RH (28 tables)

utilisateur, role, utilisateur_role, permission_app, role_permission, journal_action, departement, employe,
poste_employe, contrat_employe, competence, employe_competence, formation, employe_formation, planning_travail,
affectation_planning, pointage, demande_conge, decision_conge, badge_acces, zone_aeroport, autorisation_zone,
journal_acces_zone, plus les tables de référence et d'équipage.

**Pages :** tableau de bord RH ; utilisateurs, rôles et permissions ; employés, départements, postes ;
contrats et compétences ; formations et habilitations ; planning, présence et pointage ; congés ;
badges et accès aux zones ; historique des actions et des accès.

**Sécurité :** authentification et permissions avec Spring Security, contrôlées par le backend.

## A2. Vols et opérations (26 tables)

avion, modele_avion, compagnie_aerienne, vol, mouvement_vol, terminal, porte_embarquement, piste,
poste_stationnement_avion, affectation_stationnement_avion, hangar, comptoir_enregistrement, carrousel_bagage,
creneau_vol, escale_avion, controle_escale, societe_handling, tache_sol, engin_piste, plus les affectations
et historiques.

**Pages :** vols du jour ; compagnies, avions, modèles ; vols et horaires ; planning des pistes et créneaux ;
portes et postes de stationnement ; hangars, comptoirs, carrousels ; assistance au sol ; équipages ;
escales et statuts.

**Règles :** un avion n'est pas affecté à deux vols incompatibles ; une porte ou un poste de stationnement
n'a pas de créneaux qui se chevauchent ; les horaires sont cohérents.

## A3. Maintenance et incidents (13 tables)

equipement, intervention, plan_maintenance, incident, categorie_incident, action_incident, ordre_travail,
piece_intervention, inspection_aeroport, constat_inspection, action_corrective, exercice_urgence,
participant_exercice_urgence.

**Pages :** inventaire des équipements ; incidents ; inspections ; maintenance préventive ;
ordres de travail et techniciens ; interventions et pièces ; actions correctives ; exercices d'urgence.

## B1. Passagers, billets et bagages (18 tables) : FAIT

## B2. Parking, transports et location (17 tables)

parking_voiture, place_parking, tarif_parking, reservation_parking, session_parking, prestataire_transport,
vehicule_transport, conducteur_transport, arret_transport, ligne_navette, arret_ligne_navette, course_navette,
reservation_navette, demande_transport, client_location, vehicule_location, reservation_location_vehicule.

**Règles :** pas de réservation de place sur des périodes qui se chevauchent ; entrées et sorties cohérentes ;
frais de stationnement calculés (simulation) ; un véhicule ou un conducteur n'est pas affecté à deux courses
incompatibles.

## B3. Facturation et gestion commerciale (14 tables)

local_commercial, client_facturation, bareme_tarifaire, contrat_commercial, bail_commercial,
prestation_facturable, facture, ligne_facture, reglement_facture, avoir_facture, rapport_ventes_locataire,
budget_departement, ligne_budget, depense_operationnelle.

**Règles :** le total de la facture est calculé à partir des lignes ; un règlement n'est jamais compté deux fois ;
une facture validée ne se modifie plus, la correction passe par un avoir. Tableau de bord financier.

## B4. Achats et stocks (9 tables)

entrepot, fournisseur, article_stock, stock_entrepot, mouvement_stock, commande_achat, ligne_commande_achat,
reception_achat, ligne_reception_achat.

**Règles :** les quantités en stock viennent des réceptions enregistrées (partielles ou complètes), pas de la
création de la commande ; alertes de stock faible.

## B5. Fret et communication (6 tables)

expedition_fret, historique_fret, tache_fret, annonce_aeroport, notification_ams, destinataire_notification.

## Règle commune

Les tables communes (utilisateur, role, vol, compagnie_aerienne, departement) ne sont définies qu'une seule fois :
on fait évoluer les versions provisoires existantes, on ne les recrée pas.

## Règles de travail

- Nouvelles migrations à partir de V105 (V104 = connexion) ; ne jamais modifier une migration existante.
- Après chaque module : `mvn test`, `ng test --watch=false`, `ng build`, commit local « Module X : ... »,
  5 lignes dans `docs/avancement.md`, mise à jour du README.
- Aucun mot de passe ni clé secrète dans un fichier (variables d'environnement). Pas de `git push`.
- Décisions prises seul : `docs/decisions.md`.
