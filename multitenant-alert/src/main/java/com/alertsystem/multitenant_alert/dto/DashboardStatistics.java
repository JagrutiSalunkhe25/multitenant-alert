package com.alertsystem.multitenant_alert.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatistics {

	private Long totalAlerts;
	private Long lowCount;
	private Long mediumCount;
	private Long highCount;
}
