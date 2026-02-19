package com.alertsystem.multitenant_alert.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alertsystem.multitenant_alert.dto.AlertRequest;
import com.alertsystem.multitenant_alert.dto.UpdateStatusRequest;
import com.alertsystem.multitenant_alert.entity.Alert;
import com.alertsystem.multitenant_alert.entity.Status;
import com.alertsystem.multitenant_alert.security.JwtUtil;
import com.alertsystem.multitenant_alert.service.AlertService;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

	private final AlertService alertService;
	private final JwtUtil jwtUtil;

	public AlertController(AlertService alertService, JwtUtil jwtUtil) {
		this.alertService = alertService;
		this.jwtUtil = jwtUtil;
	}

	@PostMapping
	public ResponseEntity<Alert> createAlert(@RequestBody AlertRequest request, HttpServletRequest httpRequest) {
		Long tenantId = extractTenantId(httpRequest);
		Alert created = alertService.createAlert(request, tenantId);
		return ResponseEntity.ok(created);
	}

	@GetMapping
	public ResponseEntity<List<Alert>> getAllAlerts(HttpServletRequest httpRequest) {
		Long tenantId = extractTenantId(httpRequest);
		List<Alert> alerts = alertService.getAllAlerts(tenantId);
		return ResponseEntity.ok(alerts);
	}

	@PutMapping("/{id}/assign/{userId}")
	public ResponseEntity<Alert> assignAlert(@PathVariable Long id,
		@PathVariable Long userId,
		HttpServletRequest httpRequest) {
		Long tenantId = extractTenantId(httpRequest);
		Alert updated = alertService.assignAlert(id, userId, tenantId);
		return ResponseEntity.ok(updated);
	}

	@PutMapping("/{id}/status")
	public ResponseEntity<Alert> updateStatus(@PathVariable Long id,
		@RequestBody UpdateStatusRequest request,
		HttpServletRequest httpRequest) {
		Long tenantId = extractTenantId(httpRequest);
		Status newStatus = request.getStatus();
		Alert updated = alertService.updateStatus(id, newStatus, tenantId);
		return ResponseEntity.ok(updated);
	}

	private Long extractTenantId(HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			throw new IllegalArgumentException("Missing or invalid Authorization header");
		}

		String token = authHeader.substring(7);
		Claims claims = jwtUtil.extractClaims(token);
		Number tenantIdNumber = claims.get("tenantId", Number.class);
		if (tenantIdNumber == null) {
			throw new IllegalArgumentException("Tenant ID missing in token");
		}

		return tenantIdNumber.longValue();
	}
}
