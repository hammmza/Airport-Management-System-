package com.airport.communication.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.communication.dto.CommunicationDto;
import com.airport.communication.service.CommunicationServices;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Communication controllers (SecurityConfig):
 *   /api/communication/annonces, /notifications       COMMUNICATION_GERER
 *   GET /api/communication/annonces/actives           public (display screens)
 *   /api/communication/mes-notifications/**           any logged-in user
 */
public final class CommunicationControllers {

    private CommunicationControllers() {
    }

    @RestController
    @RequestMapping("/api/communication/annonces")
    public static class AnnonceController
            extends CrudController<CommunicationDto.AnnonceRequest, CommunicationDto.AnnonceResponse> {
        private final CommunicationServices.AnnonceService service;
        public AnnonceController(CommunicationServices.AnnonceService service) { this.service = service; }
        @Override
        protected CrudService<?, CommunicationDto.AnnonceRequest, CommunicationDto.AnnonceResponse> service() {
            return service;
        }

        @GetMapping("/actives")
        public List<CommunicationDto.AnnonceResponse> actives() {
            return service.actives();
        }
    }

    @RestController
    @RequestMapping("/api/communication/notifications")
    public static class NotificationController
            extends CrudController<CommunicationDto.NotificationRequest, CommunicationDto.NotificationResponse> {
        private final CommunicationServices.NotificationService service;
        public NotificationController(CommunicationServices.NotificationService service) { this.service = service; }
        @Override
        protected CrudService<?, CommunicationDto.NotificationRequest, CommunicationDto.NotificationResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/communication/mes-notifications")
    public static class MesNotificationsController {
        private final CommunicationServices.NotificationService service;
        public MesNotificationsController(CommunicationServices.NotificationService service) { this.service = service; }

        @GetMapping
        public List<CommunicationDto.MaNotificationResponse> mesNotifications() {
            return service.mesNotifications();
        }

        @GetMapping("/non-lues")
        public Map<String, Long> nonLues() {
            return Map.of("nombre", service.nombreNonLues());
        }

        @PostMapping("/{id}/lecture")
        public CommunicationDto.MaNotificationResponse marquerLue(@PathVariable Long id) {
            return service.marquerLue(id);
        }
    }
}
