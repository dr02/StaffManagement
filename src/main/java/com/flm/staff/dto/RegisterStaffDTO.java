package com.flm.staff.dto;

import java.time.LocalDate;

import com.flm.staff.model.Specialization;
import com.flm.staff.model.StaffType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterStaffDTO {
	@NotBlank(message = "Firstname must present") private String firstName;
	@NotBlank(message = "Lastname must present") private String lastName;
	@Size(min = 10, max = 20) private String phoneNumber;
	@NotBlank(message = "Role must present") private String role;
	private String gender;
	@Email @NotBlank(message = "Email must present") private String email;
	private LocalDate dateOfJoining;
	@PositiveOrZero private int experienceInYears;
	@Valid @NotNull(message = "Address must present for user") private StaffAddressDTO staffAddressDTO;
	@NotNull private Specialization specialization;
	@NotNull private StaffType staffType;
}
