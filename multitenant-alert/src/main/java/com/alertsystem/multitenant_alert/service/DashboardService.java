package com.alertsystem.multitenant_alert.service;

import org.springframework.stereotype.Service;

import com.alertsystem.multitenant_alert.dto.DashboardStatistics;
import com.alertsystem.multitenant_alert.entity.Severity;
import com.alertsystem.multitenant_alert.repository.AlertRepository;

@Service
public class DashboardService {

	private final AlertRepository alertRepository;

	public DashboardService(AlertRepository alertRepository) {
		this.alertRepository = alertRepository;
	}

	public DashboardStatistics getStatistics(Long tenantId) {
		Long total = alertRepository.countByTenant_Id(tenantId);
		Long low = alertRepository.countByTenant_IdAndSeverity(tenantId, Severity.LOW);
		Long medium = alertRepository.countByTenant_IdAndSeverity(tenantId, Severity.MEDIUM);
		Long high = alertRepository.countByTenant_IdAndSeverity(tenantId, Severity.HIGH);

		return new DashboardStatistics(total, low, medium, high);
	}
}
