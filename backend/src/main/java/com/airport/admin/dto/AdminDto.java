package com.airport.admin.dto;

import com.airport.admin.entity.JournalAction;
import com.airport.auth.entity.PermissionApp;
import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Users, roles, permissions and the audit log. */
public final class AdminDto {

    private AdminDto() {
    }

    /**
     * @param motDePasse only to set or change the password (8 characters minimum); empty = unchanged.
     *                   It is hashed with BCrypt and never sent back.
     */
    public record UtilisateurRequest(@NotBlank @Email @Size(max = 150) String email,
                                     @NotBlank @Size(max = 80) String nom, @NotBlank @Size(max = 80) String prenom,
                                     Boolean actif, List<Long> roleIds,
                                     @Size(min = 8, max = 100, message = "8 caractères minimum") String motDePasse) {
        @Override
        public String toString() {
            return "UtilisateurRequest[email=" + email + ", motDePasse=***]";
        }
    }

    /** Body of POST /api/admin/utilisateurs/{id}/mot-de-passe (super administrator only). */
    public record MotDePasseReinitialisationRequest(
            @NotBlank @Size(min = 8, max = 100, message = "8 caractères minimum") String nouveauMotDePasse) {
        @Override
        public String toString() {
            return "MotDePasseReinitialisationRequest[nouveauMotDePasse=***]";
        }
    }

    /**
     * @param superAdmin true for the super administrator account (badge in the list, no delete button)
     * @param administrateur true for an ADMIN or SUPER_ADMIN account (managed by the super administrator only)
     */
    public record UtilisateurResponse(Long id, String email, String nom, String prenom, String nomComplet,
                                      Boolean actif, List<Long> roleIds, List<String> roles,
                                      boolean motDePasseDefini, LocalDateTime derniereConnexion,
                                      LocalDateTime dateCreation, boolean superAdmin, boolean administrateur) {
        public static UtilisateurResponse from(Utilisateur u) {
            List<Role> roles = u.getRoles().stream().sorted(Comparator.comparing(Role::getCode)).toList();
            List<String> codes = roles.stream().map(Role::getCode).toList();
            boolean superAdmin = codes.contains("SUPER_ADMIN");
            return new UtilisateurResponse(u.getId(), u.getEmail(), u.getNom(), u.getPrenom(), u.getNomComplet(),
                    u.getActif(), roles.stream().map(Role::getId).toList(), codes,
                    u.getMotDePasseHash() != null, u.getDerniereConnexion(), u.getDateCreation(),
                    superAdmin, superAdmin || codes.contains("ADMIN"));
        }
    }

    public record RoleRequest(@NotBlank @Pattern(regexp = "^[A-Za-z_]{2,50}$", message = "Lettres et _ uniquement")
                              String code,
                              @NotBlank @Size(max = 100) String libelle, List<Long> permissionIds) {
    }

    public record RoleResponse(Long id, String code, String libelle, List<Long> permissionIds,
                               List<String> permissions) {
        public static RoleResponse from(Role r) {
            List<PermissionApp> permissions = r.getPermissions().stream()
                    .sorted(Comparator.comparing(PermissionApp::getCode)).toList();
            return new RoleResponse(r.getId(), r.getCode(), r.getLibelle(),
                    permissions.stream().map(PermissionApp::getId).toList(),
                    permissions.stream().map(PermissionApp::getCode).toList());
        }
    }

    public record PermissionResponse(Long id, String code, String libelle, String module) {
        public static PermissionResponse from(PermissionApp p) {
            return new PermissionResponse(p.getId(), p.getCode(), p.getLibelle(), p.getModule());
        }
    }

    public record JournalActionResponse(Long id, String utilisateurEmail, String methode, String chemin,
                                        Integer statutHttp, LocalDateTime dateHeure, String adresseIp) {
        public static JournalActionResponse from(JournalAction j) {
            return new JournalActionResponse(j.getId(), j.getUtilisateurEmail(), j.getMethode(), j.getChemin(),
                    j.getStatutHttp(), j.getDateHeure(), j.getAdresseIp());
        }
    }
}
