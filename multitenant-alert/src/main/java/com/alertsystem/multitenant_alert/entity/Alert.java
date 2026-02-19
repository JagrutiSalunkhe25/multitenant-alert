package com.alertsystem.multitenant_alert.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
	name = "alerts",
	indexes = {
		@Index(name = "idx_alert_tenant", columnList = "tenant_id"),
		@Index(name = "idx_alert_severity", columnList = "severity"),
		@Index(name = "idx_alert_status", columnList = "status"),
		@Index(name = "idx_alert_timestamp", columnList = "timestamp")
	}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alert {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String title;

	@Column(nullable = false, length = 2000)
	private String description;

	@Column(nullable = false)
	private String type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Severity severity;

	private Double latitude;

	private Double longitude;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Status status = Status.OPEN;

	@Column(nullable = false)
	private LocalDateTime timestamp = LocalDateTime.now();

	@ManyToOne(optional = false)
	@JoinColumn(name = "tenant_id", nullable = false)
	private Tenant tenant;

	@ManyToOne
	@JoinColumn(name = "assigned_to_id")
	private User assignedTo;
}
