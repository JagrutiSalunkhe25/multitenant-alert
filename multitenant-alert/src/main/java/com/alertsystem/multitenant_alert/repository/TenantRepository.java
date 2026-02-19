package com.alertsystem.multitenant_alert.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alertsystem.multitenant_alert.entity.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
}
