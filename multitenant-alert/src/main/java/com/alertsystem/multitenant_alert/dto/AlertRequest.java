package com.alertsystem.multitenant_alert.dto;

import com.alertsystem.multitenant_alert.entity.Severity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertRequest {

	@NotBlank
	@Size(max = 255)
	private String title;

	@NotBlank
	@Size(max = 2000)
	private String description;

	@NotBlank
	@Size(max = 255)
	private String type;

	@NotNull
	private Severity severity;

	private Double latitude;

	private Double longitude;
}
