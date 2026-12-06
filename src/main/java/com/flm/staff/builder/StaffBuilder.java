package com.flm.staff.builder;

import java.security.SecureRandom;

import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.StaffAddressDTO;
import com.flm.staff.model.Staff;
import com.flm.staff.model.StaffAddress;
import com.flm.staff.model.StaffDetails;

public class StaffBuilder {
	private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	// Thread Local to store temporary password for email notification.
	private static final ThreadLocal<String> threadLocal = new ThreadLocal<String>();
	
	public static Staff buildStaffUsingRegisterStaffDTO(RegisterStaffDTO registerStaffDTO) {
		return Staff.builder()
				.firstname(registerStaffDTO.getFirstName())
				.lastname(registerStaffDTO.getLastName())
				.phoneNumber(registerStaffDTO.getPhoneNumber())
				.role(registerStaffDTO.getRole() != null ? registerStaffDTO.getRole().toUpperCase() : null)
				.staffType(registerStaffDTO.getStaffType())
				.gender(registerStaffDTO.getGender())
				.dateOfJoining(registerStaffDTO.getDateOfJoining())
				.experienceInYears(registerStaffDTO.getExperienceInYears())
				.specialization(registerStaffDTO.getSpecialization())
				.email(registerStaffDTO.getEmail())
				.isEmployeeActive(true)
				.canLogin(true)
				.staffDetails(buildStaffDetailsUsingRegisterStaffDTO(registerStaffDTO))
				.staffAddress(buildStaffAddressUsingRegisterStaffDTO(registerStaffDTO.getStaffAddressDTO()))
				.build();
	}
	
	private static StaffDetails buildStaffDetailsUsingRegisterStaffDTO(RegisterStaffDTO registerStaffDTO) {
		String password = generateTemporaryPassword();
		threadLocal.set(password);
		return StaffDetails.builder()
				.email(registerStaffDTO.getEmail())
				.password(passwordEncoder.encode(password))
				.requiredPasswordReset(true)
				.build();
	}
	
	private static StaffAddress buildStaffAddressUsingRegisterStaffDTO(StaffAddressDTO staffAddressDTO) {
		StaffAddress staffAddress = new StaffAddress();
		BeanUtils.copyProperties(staffAddressDTO, staffAddress);
		return staffAddress;
	}
	
	private static String generateTemporaryPassword() {
		int randomNumber = 100000 + new SecureRandom().nextInt(900000);
		return String.valueOf(randomNumber);
	}
	
	public static String getPlainPassword() {
		return threadLocal.get();
	}
	
	public static void clearPlainPassword() {
		threadLocal.remove();
	}
	
	public static Staff updateStaffUsingRegisterStaffDTO(Staff staff, RegisterStaffDTO registerStaffDTO) {
		staff.setFirstname(registerStaffDTO.getFirstName());
		staff.setLastname(registerStaffDTO.getLastName());
		staff.setPhoneNumber(registerStaffDTO.getPhoneNumber());
		staff.setStaffType(registerStaffDTO.getStaffType());
		staff.setRole(registerStaffDTO.getRole().toUpperCase());
		staff.setGender(registerStaffDTO.getGender());
		staff.setSpecialization(registerStaffDTO.getSpecialization());
		staff.setDateOfJoining(registerStaffDTO.getDateOfJoining());
		staff.setExperienceInYears(registerStaffDTO.getExperienceInYears());
		staff.setEmail(registerStaffDTO.getEmail());

		BeanUtils.copyProperties(registerStaffDTO.getStaffAddressDTO(),staff.getStaffAddress());

		staff.getStaffDetails().setEmail(registerStaffDTO.getEmail());
		
		return staff;
	}
}
