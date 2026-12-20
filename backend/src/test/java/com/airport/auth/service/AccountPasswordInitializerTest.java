package com.airport.auth.service;

import com.airport.auth.AuthTestData;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountPasswordInitializerTest {

    @Mock private UtilisateurRepository utilisateurRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final Utilisateur sansMotDePasse = AuthTestData.utilisateur(1L, "admin@airport.tn", "ADMIN");

    @Test
    void storesAHashNeverThePlainValue() {
        String valeur = "pass-" + "valeur-" + 42;
        when(utilisateurRepository.findByMotDePasseHashIsNull()).thenReturn(List.of(sansMotDePasse));

        new AccountPasswordInitializer(utilisateurRepository, passwordEncoder, valeur).run(null);

        assertThat(sansMotDePasse.getMotDePasseHash()).isNotEqualTo(valeur).startsWith("$2");
        assertThat(passwordEncoder.matches(valeur, sansMotDePasse.getMotDePasseHash())).isTrue();
    }

    @Test
    void withoutTheVariableNothingChanges() {
        when(utilisateurRepository.findByMotDePasseHashIsNull()).thenReturn(List.of(sansMotDePasse));

        new AccountPasswordInitializer(utilisateurRepository, passwordEncoder, "").run(null);

        assertThat(sansMotDePasse.getMotDePasseHash()).isNull();
    }

    @Test
    void tooShortValueIsIgnored() {
        when(utilisateurRepository.findByMotDePasseHashIsNull()).thenReturn(List.of(sansMotDePasse));

        new AccountPasswordInitializer(utilisateurRepository, passwordEncoder, "court").run(null);

        assertThat(sansMotDePasse.getMotDePasseHash()).isNull();
    }
}
