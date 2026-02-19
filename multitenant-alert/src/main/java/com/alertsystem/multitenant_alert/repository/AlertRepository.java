package com.alertsystem.multitenant_alert.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alertsystem.multitenant_alert.entity.Alert;
import com.alertsystem.multitenant_alert.entity.Severity;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByTenant_Id(Long tenantId);

    Long countByTenant_Id(Long tenantId);

    Long countByTenant_IdAndSeverity(Long tenantId, Severity severity);

    Optional<Alert> findByIdAndTenant_Id(Long id, Long tenantId);
}

