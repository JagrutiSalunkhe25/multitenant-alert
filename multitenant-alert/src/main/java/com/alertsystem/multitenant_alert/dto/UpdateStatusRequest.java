package com.alertsystem.multitenant_alert.dto;

import com.alertsystem.multitenant_alert.entity.Status;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatusRequest {

	@NotNull
	private Status status;
}
