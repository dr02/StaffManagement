package com.flm.staff.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(@NotBlank(message = "Email is required") @Email String email, 
		@NotBlank(message = "Password is required") String newPassword) {
	public ResetPasswordRequest {
		if(email != null) email = email.toLowerCase();
	}
}
