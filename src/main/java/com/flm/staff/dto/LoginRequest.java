package com.flm.staff.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record LoginRequest (
		@NotBlank(message = "Email must present")
		@Email
		String email,
		@NotBlank(message = "Password is required")
		String password) {}
