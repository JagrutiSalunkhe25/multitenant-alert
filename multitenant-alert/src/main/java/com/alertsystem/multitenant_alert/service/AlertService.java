package com.alertsystem.multitenant_alert.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alertsystem.multitenant_alert.dto.AlertRequest;
import com.alertsystem.multitenant_alert.entity.Alert;
import com.alertsystem.multitenant_alert.entity.Status;
import com.alertsystem.multitenant_alert.repository.AlertRepository;
import com.alertsystem.multitenant_alert.repository.TenantRepository;
import com.alertsystem.multitenant_alert.repository.UserRepository;

@Service
public class AlertService {

	private final AlertRepository alertRepository;
	private final TenantRepository tenantRepository;
	private final UserRepository userRepository;

	public AlertService(AlertRepository alertRepository,
		TenantRepository tenantRepository,
		UserRepository userRepository) {
		this.alertRepository = alertRepository;
		this.tenantRepository = tenantRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public Alert createAlert(AlertRequest request, Long tenantId) {
		var tenant = tenantRepository.findById(tenantId)
			.orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

		var alert = new Alert();
		alert.setTitle(request.getTitle());
		alert.setDescription(request.getDescription());
		alert.setType(request.getType());
		alert.setSeverity(request.getSeverity());
		alert.setLatitude(request.getLatitude());
		alert.setLongitude(request.getLongitude());
		alert.setTenant(tenant);
		alert.setStatus(Status.OPEN);

		return alertRepository.save(alert);
	}

	@Transactional(readOnly = true)
	public List<Alert> getAllAlerts(Long tenantId) {
		return alertRepository.findByTenant_Id(tenantId);
	}

	@Transactional
	public Alert assignAlert(Long alertId, Long userId, Long tenantId) {
		var alert = alertRepository.findByIdAndTenant_Id(alertId, tenantId)
			.orElseThrow(() -> new IllegalArgumentException("Alert not found for tenant"));

		var user = userRepository.findById(userId)
			.orElseThrow(() -> new IllegalArgumentException("User not found"));

		if (!user.getTenant().getId().equals(tenantId)) {
			throw new IllegalArgumentException("User does not belong to the same tenant");
		}

		alert.setAssignedTo(user);
		return alertRepository.save(alert);
	}

	@Transactional
	public Alert updateStatus(Long alertId, Status newStatus, Long tenantId) {
		var alert = alertRepository.findByIdAndTenant_Id(alertId, tenantId)
			.orElseThrow(() -> new IllegalArgumentException("Alert not found for tenant"));

		Status current = alert.getStatus();

		if (!isValidTransition(current, newStatus)) {
			throw new IllegalStateException(
				"Invalid status transition from " + current + " to " + newStatus
			);
		}

		alert.setStatus(newStatus);
		return alertRepository.save(alert);
	}

	private boolean isValidTransition(Status current, Status next) {
		if (current == next) {
			return true;
		}

		return (current == Status.OPEN && next == Status.IN_PROGRESS)
			|| (current == Status.IN_PROGRESS && next == Status.CLOSED);
	}
}
