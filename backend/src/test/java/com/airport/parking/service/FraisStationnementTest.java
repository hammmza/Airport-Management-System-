package com.airport.parking.service;

import com.airport.parking.entity.TarifParking;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Fee simulation: 2 DT per started hour, 15 DT per day, first 15 minutes free. */
class FraisStationnementTest {

    private static final LocalDateTime ENTREE = LocalDateTime.of(2026, 11, 28, 8, 0);

    private final TarifParking tarif = tarif();

    private static TarifParking tarif() {
        TarifParking t = new TarifParking();
        t.setFranchiseMinutes(15);
        t.setPrixHeure(new BigDecimal("2.000"));
        t.setPlafondJour(new BigDecimal("15.000"));
        return t;
    }

    private BigDecimal frais(long minutes) {
        return FraisStationnement.calculer(tarif, ENTREE, ENTREE.plusMinutes(minutes));
    }

    @Test
    void shortStayIsFree() {
        assertThat(frais(10)).isEqualByComparingTo("0");
        assertThat(frais(15)).isEqualByComparingTo("0");
    }

    @Test
    void everyStartedHourIsCharged() {
        assertThat(frais(16)).isEqualByComparingTo("2");
        assertThat(frais(60)).isEqualByComparingTo("2");
        assertThat(frais(70)).isEqualByComparingTo("4");
    }

    @Test
    void oneDayNeverCostsMoreThanTheCap() {
        assertThat(frais(9 * 60)).isEqualByComparingTo("15");
        assertThat(frais(24 * 60)).isEqualByComparingTo("15");
    }

    @Test
    void severalDaysAddTheCapPerFullDayPlusTheLastHours() {
        // 26 h = 1 full day (15) + 2 hours (4)
        assertThat(frais(26 * 60)).isEqualByComparingTo("19");
        // 3 full days + 10 hours (capped at 15)
        assertThat(frais(82 * 60)).isEqualByComparingTo("60");
    }

    @Test
    void rentalPriceCountsEveryStartedDay() {
        BigDecimal tarifJour = new BigDecimal("100");
        assertThat(LocationServices.montant(tarifJour, ENTREE, ENTREE.plusHours(3))).isEqualByComparingTo("100");
        assertThat(LocationServices.montant(tarifJour, ENTREE, ENTREE.plusDays(2))).isEqualByComparingTo("200");
        assertThat(LocationServices.montant(tarifJour, ENTREE, ENTREE.plusDays(2).plusMinutes(1)))
                .isEqualByComparingTo("300");
    }
}
