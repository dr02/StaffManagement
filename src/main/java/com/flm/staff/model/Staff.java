package com.flm.staff.model;

import java.time.LocalDate;

import com.flm.staff.utils.StaffEntityListerner;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(StaffEntityListerner.class)
@Table(name = "staff")
public class Staff {
	
	@Id
	@Column(name = "staff_id", nullable = false, unique = true)
	private String staffId;
	
	@Column(nullable = false)
	private String firstname;
	
	@Column(nullable = false)
	private String lastname;

	@Column(name = "phone_number", length = 15)
	private String phoneNumber;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "staff_type")
	private StaffType staffType;
	
	@Column(nullable = false)
	private String gender;
	
	@Column(nullable = false)
	private String role;

	private String email;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 100)
	private Specialization specialization;
	
	@Column(name = "date_of_joining", nullable = false)
	private LocalDate dateOfJoining;
	
	@Column(name = "experience_in_years", nullable = false)
	private Integer experienceInYears;
	
	@Column(name = "can_login")
	private Boolean canLogin;
	
	@Column(name = "is_employee_active")
	private Boolean isEmployeeActive;
	
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "staff_details_id")
	private StaffDetails staffDetails;
	
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "staff_address_id")
	private StaffAddress staffAddress;
	
	public Staff(String firstname, String lastname, String phoneNumber, StaffType staffType, String gender, String role,
			Specialization specialization, LocalDate dateOfJoining, Integer experienceInYears, Boolean canLogin,
			Boolean isEmployeeActive, StaffDetails staffDetails, StaffAddress staffAddress) {
		super();
		this.firstname = firstname;
		this.lastname = lastname;
		this.phoneNumber = phoneNumber;
		this.staffType = staffType;
		this.gender = gender;
		this.role = role;
		this.specialization = specialization;
		this.dateOfJoining = dateOfJoining;
		this.experienceInYears = experienceInYears;
		this.canLogin = canLogin;
		this.isEmployeeActive = isEmployeeActive;
		this.staffDetails = staffDetails;
		this.staffAddress = staffAddress;
	}
}
