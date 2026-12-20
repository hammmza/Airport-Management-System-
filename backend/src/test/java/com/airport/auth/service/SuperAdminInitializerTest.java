package com.airport.auth.service;

import com.airport.admin.service.JournalSecuriteService;
import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.PermissionAppRepository;
import com.airport.auth.repository.RoleRepository;
import com.airport.auth.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SuperAdminInitializerTest {

    private static final String MOT_DE_PASSE = "test-" + "super-" + 2026;

    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PermissionAppRepository permissionRepository;
    @Mock private JournalSecuriteService journal;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final Role role = new Role(ComptesProteges.SUPER_ADMIN, "Super administrateur");

    private SuperAdminInitializer initializer(String email, String motDePasse) {
        when(roleRepository.findByCode(ComptesProteges.SUPER_ADMIN)).thenReturn(Optional.of(role));
        when(permissionRepository.findAll()).thenReturn(List.of());
        return new SuperAdminInitializer(utilisateurRepository, roleRepository, permissionRepository, encoder,
                journal, email, motDePasse);
    }

    @Test
    void missingVariablesOnlyWarnAndTheBackendStarts() {
        assertThatCode(() -> initializer("", "").run(null)).doesNotThrowAnyException();
        assertThatCode(() -> initializer("chef@airport.tn", "court").run(null)).doesNotThrowAnyException();

        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void createsTheSuperAdminWithAHashedPassword() {
        when(utilisateurRepository.findAvecRole(ComptesProteges.SUPER_ADMIN)).thenReturn(List.of());
        when(utilisateurRepository.findByEmail("chef@airport.tn")).thenReturn(Optional.empty());

        initializer(" Chef@Airport.tn ", MOT_DE_PASSE).run(null);

        ArgumentCaptor<Utilisateur> cree = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(cree.capture());
        Utilisateur superAdmin = cree.getValue();
        assertThat(superAdmin.getEmail()).isEqualTo("chef@airport.tn");
        assertThat(superAdmin.getActif()).isTrue();
        assertThat(superAdmin.getRoleCodes()).containsExactly(ComptesProteges.SUPER_ADMIN);
        assertThat(superAdmin.getMotDePasseHash()).startsWith("$2").isNotEqualTo(MOT_DE_PASSE);
        assertThat(encoder.matches(MOT_DE_PASSE, superAdmin.getMotDePasseHash())).isTrue();
    }

    @Test
    void thereIsOnlyOneSuperAdmin() {
        Utilisateur ancien = new Utilisateur("ancien@airport.tn", "A", "B");
        ancien.getRoles().add(role);
        Utilisateur existant = new Utilisateur("chef@airport.tn", "C", "D");
        existant.setActif(false);
        when(utilisateurRepository.findAvecRole(ComptesProteges.SUPER_ADMIN)).thenReturn(List.of(ancien));
        when(utilisateurRepository.findByEmail("chef@airport.tn")).thenReturn(Optional.of(existant));

        initializer("chef@airport.tn", MOT_DE_PASSE).run(null);

        assertThat(ancien.getRoleCodes()).isEmpty();
        assertThat(existant.getRoleCodes()).containsExactly(ComptesProteges.SUPER_ADMIN);
        assertThat(existant.getActif()).isTrue();
    }
}
