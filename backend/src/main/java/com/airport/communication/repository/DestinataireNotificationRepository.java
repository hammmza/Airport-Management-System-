package com.airport.communication.repository;

import com.airport.communication.entity.DestinataireNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DestinataireNotificationRepository extends JpaRepository<DestinataireNotification, Long> {

    /** The notifications of one user, newest first. */
    List<DestinataireNotification> findByUtilisateurIdOrderByNotificationDateCreationDesc(Long utilisateurId);

    long countByUtilisateurIdAndLueFalse(Long utilisateurId);

    long countByNotificationId(Long notificationId);

    long countByNotificationIdAndLueTrue(Long notificationId);

    /** Only the owner can read / mark one of his notifications. */
    Optional<DestinataireNotification> findByIdAndUtilisateurId(Long id, Long utilisateurId);
}
