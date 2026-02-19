package com.alertsystem.multitenant_alert.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alertsystem.multitenant_alert.dto.DashboardStatistics;
import com.alertsystem.multitenant_alert.security.JwtUtil;
import com.alertsystem.multitenant_alert.service.DashboardService;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

	private final DashboardService dashboardService;
	private final JwtUtil jwtUtil;

	public DashboardController(DashboardService dashboardService, JwtUtil jwtUtil) {
		this.dashboardService = dashboardService;
		this.jwtUtil = jwtUtil;
	}

	@GetMapping("/stats")
	public ResponseEntity<DashboardStatistics> getStats(HttpServletRequest request) {
		Long tenantId = extractTenantId(request);
		DashboardStatistics stats = dashboardService.getStatistics(tenantId);
		return ResponseEntity.ok(stats);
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
