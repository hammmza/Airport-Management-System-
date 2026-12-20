package com.airport.admin.service;

import com.airport.admin.dto.AdminDto.JournalActionResponse;
import com.airport.admin.dto.AdminDto.PermissionResponse;
import com.airport.admin.dto.AdminDto.RoleRequest;
import com.airport.admin.dto.AdminDto.RoleResponse;
import com.airport.admin.dto.AdminDto.UtilisateurRequest;
import com.airport.admin.dto.AdminDto.UtilisateurResponse;
import com.airport.admin.repository.JournalActionRepository;
import com.airport.auth.entity.PermissionApp;
import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.PermissionAppRepository;
import com.airport.auth.repository.RoleRepository;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.auth.service.ComptesProteges;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ForbiddenException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Textes;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Administration: user accounts, roles, permissions, audit log. */
public final class AdminServices {

    private AdminServices() {
    }

    /**
     * User accounts. Rules: unique email; the password (8 characters minimum) is stored as a BCrypt
     * hash and never returned; nobody can deactivate or delete his own account.
     *
     * Protected accounts (see ComptesProteges), checked here because the browser can be bypassed:
     *  - SUPER_ADMIN: cannot be deleted, deactivated, lose its role or change its email, by anybody
     *    (409); the role cannot be given to another account (409);
     *  - ADMIN: only the super administrator creates, changes, deactivates or deletes an ADMIN account,
     *    and gives or removes the ADMIN role (403 for the others);
     *  - the password of an existing account is changed only by the super administrator
     *    (POST /{id}/mot-de-passe); one's own password through "Mon compte" (old password required).
     * Every sensitive action, done or refused, is written in journal_action (type SECURITE).
     */
    @Service
    public static class UtilisateurAdminService
            extends CrudService<Utilisateur, UtilisateurRequest, UtilisateurResponse> {
        private final UtilisateurRepository repository;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;
        private final ComptesProteges comptesProteges;
        private final JournalSecuriteService journal;

        public UtilisateurAdminService(UtilisateurRepository repository, RoleRepository roleRepository,
                                       PasswordEncoder passwordEncoder, ComptesProteges comptesProteges,
                                       JournalSecuriteService journal) {
            this.repository = repository;
            this.roleRepository = roleRepository;
            this.passwordEncoder = passwordEncoder;
            this.comptesProteges = comptesProteges;
            this.journal = journal;
        }

        @Override protected JpaRepository<Utilisateur, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Utilisateur"; }
        @Override protected Utilisateur newEntity() { return new Utilisateur(null, null, null); }
        @Override protected Sort sort() { return Sort.by("nom", "prenom"); }

        @Override
        protected void apply(UtilisateurRequest request, Utilisateur utilisateur) {
            boolean creation = utilisateur.getId() == null;
            boolean moiMeme = !creation && Objects.equals(utilisateur.getId(), CurrentUser.id());
            boolean acteurSuperAdmin = comptesProteges.acteurEstSuperAdmin();
            boolean cibleSuperAdmin = ComptesProteges.estSuperAdmin(utilisateur);
            boolean cibleAdministrateur = ComptesProteges.estAdministrateur(utilisateur);
            Set<String> anciensRoles = utilisateur.getRoleCodes();
            String cible = creation ? request.email() : utilisateur.getEmail();

            String email = request.email().trim().toLowerCase();
            boolean actif = request.actif() == null || request.actif();
            Set<Role> roles = new HashSet<>();
            for (Long roleId : request.roleIds() != null ? request.roleIds() : List.<Long>of()) {
                roles.add(trouver(roleRepository, roleId, "Rôle"));
            }
            Set<String> nouveauxRoles = new HashSet<>();
            roles.forEach(role -> nouveauxRoles.add(role.getCode()));
            boolean motDePasse = request.motDePasse() != null && !request.motDePasse().isBlank();

            // 1. The super administrator: nobody, not even himself, can weaken this account (409).
            if (cibleSuperAdmin) {
                if (!nouveauxRoles.contains(ComptesProteges.SUPER_ADMIN)) {
                    refuser409("SUPERADMIN_ROLE_RETRAIT_REFUSE", cible,
                            "Le rôle SUPER_ADMIN ne peut pas être retiré au super administrateur.");
                }
                if (!actif) {
                    refuser409("SUPERADMIN_DESACTIVATION_REFUSEE", cible,
                            "Le compte du super administrateur ne peut pas être désactivé.");
                }
                if (!email.equals(utilisateur.getEmail())) {
                    refuser409("SUPERADMIN_EMAIL_REFUSE", cible, "L'email du super administrateur est défini "
                            + "par la variable SUPERADMIN_EMAIL et ne peut pas être modifié ici.");
                }
            } else if (nouveauxRoles.contains(ComptesProteges.SUPER_ADMIN)) {
                refuser409("SUPERADMIN_ATTRIBUTION_REFUSEE", cible,
                        "Le rôle SUPER_ADMIN ne peut pas être attribué : il n'existe qu'un seul super "
                                + "administrateur, défini par la variable SUPERADMIN_EMAIL.");
            }

            // 2. ADMIN accounts and the ADMIN role: the super administrator only (403).
            boolean roleAdminChange = anciensRoles.contains(ComptesProteges.ADMIN)
                    != nouveauxRoles.contains(ComptesProteges.ADMIN);
            if (!acteurSuperAdmin && (cibleAdministrateur || nouveauxRoles.contains(ComptesProteges.ADMIN))) {
                refuser403("COMPTE_ADMIN_REFUSE", cible, cibleSuperAdmin
                        ? "Seul le super administrateur peut modifier son compte."
                        : "Seul le super administrateur peut créer ou modifier un compte administrateur, "
                                + "et donner ou retirer le rôle ADMIN.");
            }

            // 3. Own account and passwords.
            if (!actif && moiMeme) {
                throw new BusinessRuleException("Vous ne pouvez pas désactiver votre propre compte.");
            }
            if (motDePasse && !creation) {
                if (moiMeme) {
                    throw new BusinessRuleException(
                            "Pour changer votre propre mot de passe, utilisez la page « Mon compte ».");
                }
                if (!acteurSuperAdmin) {
                    refuser403("MOT_DE_PASSE_REINIT_REFUSE", cible,
                            "Seul le super administrateur peut réinitialiser le mot de passe d'un autre compte.");
                }
            }

            repository.findByEmail(email)
                    .filter(autre -> !Objects.equals(autre.getId(), utilisateur.getId()))
                    .ifPresent(autre -> {
                        throw new BusinessRuleException("Un compte existe déjà avec l'email " + email + ".");
                    });
            boolean desactivation = !creation && Boolean.TRUE.equals(utilisateur.getActif()) && !actif;

            utilisateur.setEmail(email);
            utilisateur.setNom(request.nom().trim());
            utilisateur.setPrenom(request.prenom().trim());
            utilisateur.setActif(actif);
            utilisateur.getRoles().clear();
            utilisateur.getRoles().addAll(roles);
            if (motDePasse) {
                utilisateur.setMotDePasseHash(passwordEncoder.encode(request.motDePasse()));
            }

            if (roleAdminChange) {
                journal.enregistrer(nouveauxRoles.contains(ComptesProteges.ADMIN) ? "ROLE_ADMIN_DONNE"
                        : "ROLE_ADMIN_RETIRE", "compte=" + email, 200);
            }
            if (desactivation) {
                journal.enregistrer("COMPTE_DESACTIVE", "compte=" + email, 200);
            }
            if (motDePasse && !creation) {
                journal.enregistrer("MOT_DE_PASSE_REINITIALISE", "compte=" + email, 200);
            }
        }

        @Override
        protected void beforeDelete(Utilisateur utilisateur) {
            if (ComptesProteges.estSuperAdmin(utilisateur)) {
                refuser409("SUPERADMIN_SUPPRESSION_REFUSEE", utilisateur.getEmail(),
                        "Le compte du super administrateur ne peut pas être supprimé.");
            }
            if (Objects.equals(utilisateur.getId(), CurrentUser.id())) {
                throw new BusinessRuleException("Vous ne pouvez pas supprimer votre propre compte.");
            }
            if (ComptesProteges.estAdministrateur(utilisateur)) {
                if (!comptesProteges.acteurEstSuperAdmin()) {
                    refuser403("COMPTE_ADMIN_SUPPRESSION_REFUSEE", utilisateur.getEmail(),
                            "Seul le super administrateur peut supprimer un compte administrateur.");
                }
                journal.enregistrer("COMPTE_ADMIN_SUPPRIME", "compte=" + utilisateur.getEmail(), 200);
            }
        }

        /** The super administrator gives a new password to another account (forgotten password...). */
        @Transactional
        public void reinitialiserMotDePasse(Long id, String nouveauMotDePasse) {
            Utilisateur utilisateur = findEntity(id);
            if (!comptesProteges.acteurEstSuperAdmin()) {
                refuser403("MOT_DE_PASSE_REINIT_REFUSE", utilisateur.getEmail(),
                        "Seul le super administrateur peut réinitialiser le mot de passe d'un autre compte.");
            }
            if (Objects.equals(id, CurrentUser.id())) {
                throw new BusinessRuleException(
                        "Pour changer votre propre mot de passe, utilisez la page « Mon compte ».");
            }
            utilisateur.setMotDePasseHash(passwordEncoder.encode(nouveauMotDePasse));
            journal.enregistrer("MOT_DE_PASSE_REINITIALISE", "compte=" + utilisateur.getEmail(), 200);
        }

        private void refuser409(String action, String compte, String message) {
            journal.enregistrer(action, "compte=" + compte, 409);
            throw new BusinessRuleException(message);
        }

        private void refuser403(String action, String compte, String message) {
            journal.enregistrer(action, "compte=" + compte, 403);
            throw new ForbiddenException(message);
        }

        @Override
        protected UtilisateurResponse toResponse(Utilisateur entity) {
            return UtilisateurResponse.from(entity);
        }
    }

    /**
     * Roles and their permissions. The ADMIN role cannot be deleted nor renamed, and only the super
     * administrator may change it. The SUPER_ADMIN role is managed by the backend only: it cannot be
     * created, changed nor deleted through the API (it always keeps every permission).
     */
    @Service
    public static class RoleService extends CrudService<Role, RoleRequest, RoleResponse> {
        static final String ADMIN = ComptesProteges.ADMIN;
        static final String SUPER_ADMIN = ComptesProteges.SUPER_ADMIN;

        private final RoleRepository repository;
        private final PermissionAppRepository permissionRepository;
        private final ComptesProteges comptesProteges;
        private final JournalSecuriteService journal;

        public RoleService(RoleRepository repository, PermissionAppRepository permissionRepository,
                           ComptesProteges comptesProteges, JournalSecuriteService journal) {
            this.repository = repository;
            this.permissionRepository = permissionRepository;
            this.comptesProteges = comptesProteges;
            this.journal = journal;
        }

        @Override protected JpaRepository<Role, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Rôle"; }
        @Override protected Role newEntity() { return new Role(null, null); }
        @Override protected Sort sort() { return Sort.by("code"); }

        @Override
        protected void apply(RoleRequest request, Role role) {
            String code = Textes.majuscules(request.code());
            if (SUPER_ADMIN.equals(role.getCode()) || SUPER_ADMIN.equals(code)) {
                journal.enregistrer("ROLE_SUPERADMIN_REFUSE", "role=" + code, 409);
                throw new BusinessRuleException("Le rôle SUPER_ADMIN est géré par le système : "
                        + "il ne peut être ni créé, ni modifié, ni renommé.");
            }
            if (ADMIN.equals(role.getCode()) && !comptesProteges.acteurEstSuperAdmin()) {
                journal.enregistrer("ROLE_ADMIN_MODIF_REFUSEE", "role=ADMIN", 403);
                throw new ForbiddenException("Seul le super administrateur peut modifier le rôle ADMIN.");
            }
            if (ADMIN.equals(role.getCode()) && !ADMIN.equals(code)) {
                throw new BusinessRuleException("Le rôle ADMIN ne peut pas être renommé.");
            }
            repository.findByCode(code)
                    .filter(autre -> !Objects.equals(autre.getId(), role.getId()))
                    .ifPresent(autre -> {
                        throw new BusinessRuleException("Le rôle " + code + " existe déjà.");
                    });
            Set<PermissionApp> permissions = new HashSet<>();
            for (Long id : request.permissionIds() != null ? request.permissionIds() : List.<Long>of()) {
                permissions.add(trouver(permissionRepository, id, "Permission"));
            }
            role.setCode(code);
            role.setLibelle(request.libelle().trim());
            role.getPermissions().clear();
            role.getPermissions().addAll(permissions);
        }

        @Override
        protected void beforeDelete(Role role) {
            if (SUPER_ADMIN.equals(role.getCode())) {
                journal.enregistrer("ROLE_SUPERADMIN_REFUSE", "role=SUPER_ADMIN", 409);
                throw new BusinessRuleException("Le rôle SUPER_ADMIN ne peut pas être supprimé.");
            }
            if (ADMIN.equals(role.getCode())) {
                throw new BusinessRuleException("Le rôle ADMIN ne peut pas être supprimé.");
            }
        }

        @Override
        protected RoleResponse toResponse(Role entity) {
            return RoleResponse.from(entity);
        }
    }

    /** Read-only lists: permissions and the audit log. */
    @Service
    @Transactional(readOnly = true)
    public static class AdminQueryService {
        private static final int MAX_LIGNES_JOURNAL = 500;

        private final PermissionAppRepository permissionRepository;
        private final JournalActionRepository journalRepository;

        public AdminQueryService(PermissionAppRepository permissionRepository,
                                 JournalActionRepository journalRepository) {
            this.permissionRepository = permissionRepository;
            this.journalRepository = journalRepository;
        }

        public List<PermissionResponse> permissions() {
            return permissionRepository.findAll(Sort.by("module", "code")).stream()
                    .map(PermissionResponse::from).toList();
        }

        /** The latest 500 write actions. Filters: ?utilisateur= (part of the email), ?methode=. */
        public List<JournalActionResponse> journal(Map<String, String> filters) {
            String utilisateur = filters.get("utilisateur");
            String methode = filters.get("methode");
            return journalRepository.findAll(Sort.by(Sort.Direction.DESC, "dateHeure", "id")).stream()
                    .filter(j -> utilisateur == null || utilisateur.isBlank()
                            || j.getUtilisateurEmail().contains(utilisateur.trim().toLowerCase()))
                    .filter(j -> methode == null || methode.isBlank() || j.getMethode().equals(methode))
                    .limit(MAX_LIGNES_JOURNAL)
                    .map(JournalActionResponse::from)
                    .toList();
        }
    }
}
