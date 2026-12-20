package com.airport.auth.repository;

import com.airport.auth.entity.Utilisateur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Access to the "utilisateur" table.
 *
 * Extending JpaRepository gives findAll, findById, save, deleteById...
 * without writing any SQL. Spring creates the implementation at startup.
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /** Spring builds the query from the method name: WHERE email = ? */
    Optional<Utilisateur> findByEmail(String email);

    /**
     * Used by the login: loads the user with its roles and their permissions
     * in one query (@EntityGraph), and ignores upper/lower case in the email.
     */
    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<Utilisateur> findWithPermissionsByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<Utilisateur> findWithPermissionsById(Long id);

    /** Accounts without a password hash yet (seeded accounts on first startup). */
    List<Utilisateur> findByMotDePasseHashIsNull();

    /** Recipients of a notification: every active user... */
    List<Utilisateur> findByActifTrue();

    /** Every account having one role, active or not (used for the single SUPER_ADMIN). */
    @Query("select distinct u from Utilisateur u join u.roles r where r.code = :code")
    List<Utilisateur> findAvecRole(@Param("code") String code);

    /** ...or the active users having one role. */
    @Query("select distinct u from Utilisateur u join u.roles r where r.code = :code and u.actif = true")
    List<Utilisateur> findActifsAvecRole(@Param("code") String code);
}
