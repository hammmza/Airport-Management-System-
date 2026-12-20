package com.airport.auth.repository;

import com.airport.auth.entity.PermissionApp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionAppRepository extends JpaRepository<PermissionApp, Long> {
}
