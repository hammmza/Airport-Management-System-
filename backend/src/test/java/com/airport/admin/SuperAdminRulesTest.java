package com.airport.admin;

import com.airport.admin.dto.AdminDto.RoleRequest;
import com.airport.admin.dto.AdminDto.UtilisateurRequest;
import com.airport.admin.service.AdminServices;
import com.airport.admin.service.JournalSecuriteService;
import com.airport.auth.dto.ChangementMotDePasseRequest;
import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.PermissionAppRepository;
import com.airport.auth.repository.RoleRepository;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.auth.service.ComptesProteges;
import com.airport.auth.service.MonCompteService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ForbiddenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The super administrator cannot be deleted, deactivated nor lose his role, by anybody;
 * an ADMIN cannot manage the other ADMIN accounts. The rules are checked in the services
 * (the backend), whatever the Angular interface shows.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SuperAdminRulesTest {

    /** Test values only, built at runtime: no real password is written in the code. */
    private static final String ANCIEN = "test-" + "ancien-" + 2026;
    private static final String NOUVEAU = "test-" + "nouveau-" + 2026;

    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PermissionAppRepository permissionRepository;
    @Mock private JournalSecuriteService journal;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    private AdminServices.UtilisateurAdminService service;
    private Role roleSuperAdmin;
    private Role roleAdmin;
    private Role roleAgent;
    private Utilisateur superAdmin;
    private Utilisateur admin;
    private Utilisateur autreAdmin;
    private Utilisateur agent;

    @BeforeEach
    void setUp() {
        roleSuperAdmin = role(1L, ComptesProteges.SUPER_ADMIN);
        roleAdmin = role(2L, ComptesProteges.ADMIN);
        roleAgent = role(3L, "AGENT_OPERATIONS");
        superAdmin = compte(10L, "chef@airport.tn", roleSuperAdmin);
        admin = compte(11L, "admin@airport.tn", roleAdmin);
        autreAdmin = compte(12L, "admin2@airport.tn", roleAdmin);
        agent = compte(13L, "ops@airport.tn", roleAgent);

        when(utilisateurRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(utilisateurRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service = new AdminServices.UtilisateurAdminService(utilisateurRepository, roleRepository, encoder,
                new ComptesProteges(utilisateurRepository), journal);
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    // ---------- the super administrator is indestructible (409) ----------

    @Test
    void nobodyCanDeleteTheSuperAdminNotEvenHimself() {
        connecte(admin);
        assertThatThrownBy(() -> service.delete(10L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Le compte du super administrateur ne peut pas être supprimé.");

        connecte(superAdmin);
        assertThatThrownBy(() -> service.delete(10L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Le compte du super administrateur ne peut pas être supprimé.");

        verify(utilisateurRepository, never()).delete(any());
        verify(journal, org.mockito.Mockito.times(2))
                .enregistrer(eq("SUPERADMIN_SUPPRESSION_REFUSEE"), anyString(), eq(409));
    }

    @Test
    void nobodyCanDeactivateTheSuperAdmin() {
        connecte(admin);
        assertThatThrownBy(() -> service.update(10L, requete(superAdmin, false, 1L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Le compte du super administrateur ne peut pas être désactivé.");

        connecte(superAdmin);
        assertThatThrownBy(() -> service.update(10L, requete(superAdmin, false, 1L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Le compte du super administrateur ne peut pas être désactivé.");

        assertThat(superAdmin.getActif()).isTrue();
    }

    @Test
    void theSuperAdminRoleCannotBeRemovedFromTheSuperAdmin() {
        connecte(superAdmin);
        assertThatThrownBy(() -> service.update(10L, requete(superAdmin, true, 2L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Le rôle SUPER_ADMIN ne peut pas être retiré au super administrateur.");

        connecte(admin);
        assertThatThrownBy(() -> service.update(10L, requete(superAdmin, true)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ne peut pas être retiré");

        assertThat(superAdmin.getRoleCodes()).containsExactly(ComptesProteges.SUPER_ADMIN);
    }

    @Test
    void theSuperAdminRoleCannotBeGivenToAnotherAccount() {
        connecte(superAdmin);
        assertThatThrownBy(() -> service.update(13L, requete(agent, true, 1L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ne peut pas être attribué");
        assertThatThrownBy(() -> service.create(new UtilisateurRequest("nouveau@airport.tn", "N", "P", true,
                List.of(1L), NOUVEAU)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ne peut pas être attribué");

        assertThat(agent.getRoleCodes()).containsExactly("AGENT_OPERATIONS");
    }

    @Test
    void theSuperAdminCanStillEditHisNameAndKeepsHisRole() {
        connecte(superAdmin);
        var response = service.update(10L, new UtilisateurRequest("chef@airport.tn", "Nouveau", "Nom", true,
                List.of(1L), null));

        assertThat(response.superAdmin()).isTrue();
        assertThat(superAdmin.getNom()).isEqualTo("Nouveau");
    }

    // ---------- ADMIN accounts: the super administrator only (403) ----------

    @Test
    void anAdminCannotDeleteAnotherAdmin() {
        connecte(admin);

        assertThatThrownBy(() -> service.delete(12L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Seul le super administrateur peut supprimer un compte administrateur.");

        verify(utilisateurRepository, never()).delete(any());
        verify(journal).enregistrer(eq("COMPTE_ADMIN_SUPPRESSION_REFUSEE"), anyString(), eq(403));
    }

    @Test
    void anAdminCannotDeactivateAnotherAdminNorGiveOrRemoveTheAdminRole() {
        connecte(admin);

        assertThatThrownBy(() -> service.update(12L, requete(autreAdmin, false, 2L)))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> service.update(12L, requete(autreAdmin, true, 3L)))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> service.update(13L, requete(agent, true, 2L, 3L)))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> service.create(new UtilisateurRequest("nouveau@airport.tn", "N", "P", true,
                List.of(2L), NOUVEAU)))
                .isInstanceOf(ForbiddenException.class);

        assertThat(autreAdmin.getActif()).isTrue();
        assertThat(agent.getRoleCodes()).containsExactly("AGENT_OPERATIONS");
    }

    @Test
    void anAdminStillManagesTheOtherAccounts() {
        connecte(admin);

        service.update(13L, requete(agent, false, 3L));
        service.delete(13L);

        assertThat(agent.getActif()).isFalse();
        verify(utilisateurRepository).delete(agent);
    }

    @Test
    void theSuperAdminManagesTheAdmins() {
        connecte(superAdmin);

        service.update(13L, requete(agent, true, 2L, 3L));
        assertThat(agent.getRoleCodes()).contains(ComptesProteges.ADMIN);
        verify(journal).enregistrer(eq("ROLE_ADMIN_DONNE"), anyString(), eq(200));

        service.delete(12L);
        verify(utilisateurRepository).delete(autreAdmin);
    }

    // ---------- passwords ----------

    @Test
    void onlyTheSuperAdminResetsThePasswordOfAnotherAccount() {
        connecte(admin);
        assertThatThrownBy(() -> service.reinitialiserMotDePasse(13L, NOUVEAU))
                .isInstanceOf(ForbiddenException.class);
        assertThat(agent.getMotDePasseHash()).isNull();

        connecte(superAdmin);
        service.reinitialiserMotDePasse(13L, NOUVEAU);
        assertThat(encoder.matches(NOUVEAU, agent.getMotDePasseHash())).isTrue();
        verify(journal).enregistrer(eq("MOT_DE_PASSE_REINITIALISE"), anyString(), eq(200));

        assertThatThrownBy(() -> service.reinitialiserMotDePasse(10L, NOUVEAU))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Mon compte");
    }

    @Test
    void everyUserChangesHisOwnPasswordWithTheOldOne() {
        MonCompteService monCompte = new MonCompteService(utilisateurRepository, encoder, journal);
        agent.setMotDePasseHash(encoder.encode(ANCIEN));

        assertThatThrownBy(() -> monCompte.changerMotDePasse(13L, new ChangementMotDePasseRequest(NOUVEAU, NOUVEAU)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("L'ancien mot de passe est incorrect.");
        assertThat(encoder.matches(ANCIEN, agent.getMotDePasseHash())).isTrue();

        monCompte.changerMotDePasse(13L, new ChangementMotDePasseRequest(ANCIEN, NOUVEAU));
        assertThat(encoder.matches(NOUVEAU, agent.getMotDePasseHash())).isTrue();
        verify(journal).enregistrer(eq("MOT_DE_PASSE_MODIFIE"), anyString(), eq(200));
    }

    // ---------- the SUPER_ADMIN role itself ----------

    @Test
    void theSuperAdminRoleCannotBeChangedNorDeleted() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(roleSuperAdmin));
        var roles = new AdminServices.RoleService(roleRepository, permissionRepository,
                new ComptesProteges(utilisateurRepository), journal);
        connecte(superAdmin);

        assertThatThrownBy(() -> roles.update(1L, new RoleRequest("SUPER_ADMIN", "X", List.of())))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> roles.delete(1L))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> roles.create(new RoleRequest("super_admin", "Copie", List.of())))
                .isInstanceOf(BusinessRuleException.class);
    }

    // ---------- helpers ----------

    private Role role(long id, String code) {
        Role role = new Role(code, code);
        ReflectionTestUtils.setField(role, "id", id);
        when(roleRepository.findById(id)).thenReturn(Optional.of(role));
        return role;
    }

    private Utilisateur compte(long id, String email, Role role) {
        Utilisateur utilisateur = new Utilisateur(email, "Test", "Compte");
        ReflectionTestUtils.setField(utilisateur, "id", id);
        utilisateur.getRoles().add(role);
        when(utilisateurRepository.findById(id)).thenReturn(Optional.of(utilisateur));
        return utilisateur;
    }

    private static UtilisateurRequest requete(Utilisateur u, boolean actif, Long... roleIds) {
        return new UtilisateurRequest(u.getEmail(), u.getNom(), u.getPrenom(), actif, List.of(roleIds), null);
    }

    private static void connecte(Utilisateur u) {
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(Jwt.withTokenValue("t")
                .header("alg", "HS256").subject(String.valueOf(u.getId())).claim("email", u.getEmail()).build()));
    }
}
