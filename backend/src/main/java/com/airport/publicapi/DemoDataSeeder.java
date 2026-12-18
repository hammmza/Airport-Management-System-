package com.airport.publicapi;

import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.RoleRepository;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.util.CodeGenerator;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.VolRepository;
import com.airport.passengers.entity.Bagage;
import com.airport.passengers.entity.Billet;
import com.airport.passengers.entity.CanalEnregistrement;
import com.airport.passengers.entity.ClasseVoyage;
import com.airport.passengers.entity.Enregistrement;
import com.airport.passengers.entity.ModePaiement;
import com.airport.passengers.entity.Paiement;
import com.airport.passengers.entity.Passager;
import com.airport.passengers.entity.Reservation;
import com.airport.passengers.entity.StatutBagage;
import com.airport.passengers.entity.StatutBillet;
import com.airport.passengers.entity.StatutPaiement;
import com.airport.passengers.entity.StatutReservation;
import com.airport.passengers.entity.TypeBagage;
import com.airport.passengers.repository.BagageRepository;
import com.airport.passengers.repository.BilletRepository;
import com.airport.passengers.repository.EnregistrementRepository;
import com.airport.passengers.repository.PaiementRepository;
import com.airport.passengers.repository.PassagerRepository;
import com.airport.passengers.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Idempotent synthetic DEMO dataset generator for DJE Airport (-90 days to +30 days).
 * Disabled when app.demo-seed.enabled=false (never inserts synthetic data in production).
 */
@Component
@Order(200)
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final boolean enabled;
    private final String demoPassword;
    private final CompagnieAerienneRepository compagnieRepo;
    private final VolRepository volRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final PassagerRepository passagerRepo;
    private final ReservationRepository reservationRepo;
    private final PaiementRepository paiementRepo;
    private final BilletRepository billetRepo;
    private final EnregistrementRepository enregistrementRepo;
    private final BagageRepository bagageRepo;

    public DemoDataSeeder(@Value("${app.demo-seed.enabled:true}") boolean enabled,
                          @Value("${app.demo-password:}") String demoPassword,
                          CompagnieAerienneRepository compagnieRepo,
                          VolRepository volRepo,
                          UtilisateurRepository utilisateurRepo,
                          RoleRepository roleRepo,
                          PasswordEncoder passwordEncoder,
                          PassagerRepository passagerRepo,
                          ReservationRepository reservationRepo,
                          PaiementRepository paiementRepo,
                          BilletRepository billetRepo,
                          EnregistrementRepository enregistrementRepo,
                          BagageRepository bagageRepo) {
        this.enabled = enabled;
        this.demoPassword = demoPassword;
        this.compagnieRepo = compagnieRepo;
        this.volRepo = volRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
        this.passagerRepo = passagerRepo;
        this.reservationRepo = reservationRepo;
        this.paiementRepo = paiementRepo;
        this.billetRepo = billetRepo;
        this.enregistrementRepo = enregistrementRepo;
        this.bagageRepo = bagageRepo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        List<CompagnieAerienne> airlines = ensureDjeAirlines();
        List<Passager> demoPassengers = ensureDemoPassengers();

        if (volRepo.count() >= 60) {
            return; // Already seeded
        }

        log.info("Seeding DJE Airport synthetic DEMO dataset (-90d to +30d)...");
        Random rng = new Random(20261217L);
        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        String[] destinations = {"TUN", "CDG", "ORY", "LYS", "MRS", "NCE", "FRA", "DUS", "BRU", "GVA", "FCO", "LGW"};

        List<Vol> createdFlights = new ArrayList<>();
        for (int dayOffset = -90; dayOffset <= 30; dayOffset++) {
            int flightsPerDay = (dayOffset >= -2 && dayOffset <= 7) ? 4 : 2;
            for (int slot = 0; slot < flightsPerDay; slot++) {
                CompagnieAerienne airline = airlines.get((Math.abs(dayOffset) + slot) % airlines.size());
                String remote = destinations[(Math.abs(dayOffset * 3) + slot * 5) % destinations.length];
                boolean isDeparture = (slot % 2 == 0);

                LocalDateTime dep = now.plusDays(dayOffset).withHour(6 + (slot * 4) % 16).withMinute((slot * 15) % 60);
                LocalDateTime arr = dep.plusMinutes(90 + rng.nextInt(120));

                Vol vol = new Vol();
                vol.setCompagnie(airline);
                vol.setNumeroVol(airline.getCodeIata() + (400 + Math.abs(dayOffset * 7 + slot * 13) % 580));
                vol.setAeroportDepart(isDeparture ? "DJE" : remote);
                vol.setAeroportArrivee(isDeparture ? remote : "DJE");
                vol.setDateHeureDepart(dep);
                vol.setDateHeureArrivee(arr);
                vol.setCapacite(140 + (slot % 3) * 20);

                if (dayOffset < 0) {
                    int roll = rng.nextInt(20);
                    if (roll == 0) {
                        vol.setStatut(StatutVol.ANNULE);
                    } else {
                        vol.setStatut(StatutVol.ARRIVE);
                        int delayMin = roll <= 3 ? 25 + rng.nextInt(45) : rng.nextInt(10);
                        vol.setDateHeureDepartReelle(dep.plusMinutes(delayMin));
                        vol.setDateHeureArriveeReelle(arr.plusMinutes(delayMin));
                    }
                } else if (dayOffset == 0) {
                    vol.setStatut(slot == 0 ? StatutVol.EMBARQUEMENT : (slot == 1 ? StatutVol.RETARDE : StatutVol.PROGRAMME));
                } else {
                    vol.setStatut(rng.nextInt(18) == 0 ? StatutVol.RETARDE : StatutVol.PROGRAMME);
                }
                createdFlights.add(volRepo.save(vol));
            }
        }

        // Seed reservations, tickets, check-ins, and baggage across flights
        for (int i = 0; i < createdFlights.size(); i++) {
            Vol vol = createdFlights.get(i);
            if (vol.getStatut() == StatutVol.ANNULE) {
                continue;
            }
            int bookingsForFlight = 2 + (i % 3);
            for (int b = 0; b < bookingsForFlight; b++) {
                Passager p = demoPassengers.get((i + b) % demoPassengers.size());
                if (reservationRepo.existsByPassagerIdAndVolIdAndStatutNot(p.getId(), vol.getId(), StatutReservation.ANNULEE)) {
                    continue;
                }
                ClasseVoyage cls = (b % 5 == 0) ? ClasseVoyage.AFFAIRES : ClasseVoyage.ECONOMIQUE;
                Reservation res = new Reservation();
                res.setReference(uniqueRef());
                res.setPassager(p);
                res.setVol(vol);
                res.setClasse(cls);
                res.setMontant(cls.getPrixBase());
                res.setStatut(StatutReservation.CONFIRMEE);
                res.setDateReservation(vol.getDateHeureDepart().minusDays(5));
                res = reservationRepo.save(res);

                Paiement pay = new Paiement();
                pay.setReservation(res);
                pay.setMontant(res.getMontant());
                pay.setMode(ModePaiement.CARTE);
                pay.setStatut(StatutPaiement.ACCEPTE);
                pay.setReferenceTransaction("TRX-" + CodeGenerator.alphanumeric(12));
                paiementRepo.save(pay);

                Billet billet = new Billet();
                billet.setReservation(res);
                billet.setNumeroBillet("TKT" + CodeGenerator.digits(10));
                billet.setStatut(vol.getStatut() == StatutVol.ARRIVE ? StatutBillet.UTILISE : StatutBillet.EMIS);
                billet = billetRepo.save(billet);

                if (vol.getStatut() == StatutVol.ARRIVE || vol.getStatut() == StatutVol.EMBARQUEMENT) {
                    Enregistrement enr = new Enregistrement();
                    enr.setBillet(billet);
                    enr.setCanal(b % 2 == 0 ? CanalEnregistrement.EN_LIGNE : CanalEnregistrement.COMPTOIR);
                    enr = enregistrementRepo.save(enr);

                    Bagage bag = new Bagage();
                    bag.setEnregistrement(enr);
                    bag.setNumeroEtiquette(vol.getCompagnie().getCodeIata() + CodeGenerator.digits(6));
                    bag.setType(TypeBagage.SOUTE);
                    bag.setPoidsKg(new BigDecimal("18.50"));
                    bag.setStatut(vol.getStatut() == StatutVol.ARRIVE ? StatutBagage.LIVRE : StatutBagage.CHARGE);
                    bagageRepo.save(bag);
                }
            }
        }
        log.info("DJE Airport DEMO dataset seeded ({} flights).", createdFlights.size());
    }

    private List<CompagnieAerienne> ensureDjeAirlines() {
        record AirlineSeed(String iata, String oaci, String nom, String pays) {}
        List<AirlineSeed> seeds = List.of(
                new AirlineSeed("TU", "TAR", "Tunisair", "Tunisie"),
                new AirlineSeed("UG", "TUX", "Tunisair Express", "Tunisie"),
                new AirlineSeed("BJ", "LBT", "Nouvelair", "Tunisie"),
                new AirlineSeed("TO", "TVF", "Transavia France", "France"),
                new AirlineSeed("X3", "TUI", "TUIfly", "Allemagne"),
                new AirlineSeed("NO", "NOS", "Neos", "Italie")
        );
        List<CompagnieAerienne> existing = new ArrayList<>(compagnieRepo.findAll());
        for (AirlineSeed s : seeds) {
            boolean found = existing.stream().anyMatch(c -> s.iata().equalsIgnoreCase(c.getCodeIata()));
            if (!found) {
                CompagnieAerienne c = new CompagnieAerienne();
                c.setCodeIata(s.iata());
                c.setCodeOaci(s.oaci());
                c.setNom(s.nom());
                c.setPays(s.pays());
                c.setActif(true);
                existing.add(compagnieRepo.save(c));
            }
        }
        return existing;
    }

    private List<Passager> ensureDemoPassengers() {
        Role passengerRole = roleRepo.findByCode("PASSENGER").orElse(null);
        String rawPass = (demoPassword != null && demoPassword.length() >= 8)
                ? demoPassword
                : "DemoPassenger2026!";

        record PaxSeed(String email, String nom, String prenom, String nat) {}
        List<PaxSeed> seeds = List.of(
                new PaxSeed("yasmine.benali@passenger.test", "Ben Ali", "Yasmine", "Tunisienne"),
                new PaxSeed("karim.trabelsi@passenger.test", "Trabelsi", "Karim", "Tunisienne"),
                new PaxSeed("sofia.mansouri@passenger.test", "Mansouri", "Sofia", "Française"),
                new PaxSeed("mehdi.gharbi@passenger.test", "Gharbi", "Mehdi", "Tunisienne"),
                new PaxSeed("claire.laurent@passenger.test", "Laurent", "Claire", "Française"),
                new PaxSeed("lukas.meyer@passenger.test", "Meyer", "Lukas", "Allemande")
        );

        List<Passager> list = new ArrayList<>();
        for (PaxSeed s : seeds) {
            Utilisateur user = utilisateurRepo.findByEmail(s.email()).orElseGet(() -> {
                Utilisateur u = new Utilisateur();
                u.setEmail(s.email());
                u.setNom(s.nom());
                u.setPrenom(s.prenom());
                u.setActif(true);
                u.setMotDePasseHash(passwordEncoder.encode(rawPass));
                if (passengerRole != null) {
                    u.getRoles().add(passengerRole);
                }
                return utilisateurRepo.save(u);
            });

            Passager pax = passagerRepo.findByEmailIgnoreCase(s.email()).orElseGet(() -> {
                Passager p = new Passager();
                p.setEmail(s.email());
                p.setNom(s.nom());
                p.setPrenom(s.prenom());
                p.setNationalite(s.nat());
                p.setUtilisateur(user);
                return passagerRepo.save(p);
            });
            if (pax.getUtilisateur() == null) {
                pax.setUtilisateur(user);
                pax = passagerRepo.save(pax);
            }
            list.add(pax);
        }
        return list;
    }

    private String uniqueRef() {
        String ref;
        do {
            ref = CodeGenerator.alphanumeric(6);
        } while (reservationRepo.existsByReference(ref));
        return ref;
    }
}
