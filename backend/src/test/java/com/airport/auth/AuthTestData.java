package com.airport.auth;

import com.airport.auth.entity.PermissionApp;
import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import org.springframework.test.util.ReflectionTestUtils;

/** Small helpers that build users for the authentication tests. */
public final class AuthTestData {

    private AuthTestData() {
    }

    /** A user with one role that gives the listed permissions. */
    public static Utilisateur utilisateur(long id, String email, String roleCode, String... permissions) {
        Utilisateur utilisateur = new Utilisateur(email, "Test", "Agent");
        ReflectionTestUtils.setField(utilisateur, "id", id);
        Role role = new Role(roleCode, roleCode);
        for (String code : permissions) {
            role.getPermissions().add(new PermissionApp(code, code, "TEST"));
        }
        utilisateur.getRoles().add(role);
        return utilisateur;
    }
}
