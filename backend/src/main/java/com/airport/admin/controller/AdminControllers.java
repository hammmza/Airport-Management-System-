package com.airport.admin.controller;

import com.airport.admin.dto.AdminDto;
import com.airport.admin.service.AdminServices;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.rh.dto.RhDto;
import com.airport.rh.service.AccesServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Administration, under /api/admin (permission UTILISATEURS_GERER),
 * except the two logs under /api/admin/journal (permission JOURNAL_LIRE).
 */
public final class AdminControllers {

    private AdminControllers() {
    }

    @RestController
    @RequestMapping("/api/admin/utilisateurs")
    public static class UtilisateurController
            extends CrudController<AdminDto.UtilisateurRequest, AdminDto.UtilisateurResponse> {
        private final AdminServices.UtilisateurAdminService service;
        public UtilisateurController(AdminServices.UtilisateurAdminService service) { this.service = service; }
        @Override
        protected CrudService<?, AdminDto.UtilisateurRequest, AdminDto.UtilisateurResponse> service() {
            return service;
        }

        /** The super administrator resets the password of another account (403 for anybody else). */
        @PostMapping("/{id}/mot-de-passe")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void reinitialiserMotDePasse(@PathVariable Long id,
                                            @Valid @RequestBody AdminDto.MotDePasseReinitialisationRequest request) {
            service.reinitialiserMotDePasse(id, request.nouveauMotDePasse());
        }
    }

    @RestController
    @RequestMapping("/api/admin/roles")
    public static class RoleController extends CrudController<AdminDto.RoleRequest, AdminDto.RoleResponse> {
        private final AdminServices.RoleService service;
        public RoleController(AdminServices.RoleService service) { this.service = service; }
        @Override protected CrudService<?, AdminDto.RoleRequest, AdminDto.RoleResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/admin")
    public static class AdminController {
        private final AdminServices.AdminQueryService queryService;
        private final AccesServices.ControleAccesService accesService;

        public AdminController(AdminServices.AdminQueryService queryService,
                               AccesServices.ControleAccesService accesService) {
            this.queryService = queryService;
            this.accesService = accesService;
        }

        @GetMapping("/permissions")
        public List<AdminDto.PermissionResponse> permissions() {
            return queryService.permissions();
        }

        /** History of the write actions (audit). */
        @GetMapping("/journal/actions")
        public List<AdminDto.JournalActionResponse> journalActions(@RequestParam Map<String, String> filters) {
            return queryService.journal(filters);
        }

        /** History of the badge reads at the zone doors. */
        @GetMapping("/journal/acces")
        public List<RhDto.JournalAccesResponse> journalAcces(@RequestParam Map<String, String> filters) {
            return accesService.journal(filters);
        }
    }
}
