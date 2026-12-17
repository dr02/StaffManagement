package com.flm.staff.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flm.staff.builder.StaffBuilder;
import com.flm.staff.builder.StaffDTOBuilder;
import com.flm.staff.dao.StaffDetailsRepository;
import com.flm.staff.dao.StaffRepository;
import com.flm.staff.dto.EmailRequestDto;
import com.flm.staff.dto.LoginRequest;
import com.flm.staff.dto.LoginResponse;
import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.ResetPasswordRequest;
import com.flm.staff.dto.StaffDetailsDTO;
import com.flm.staff.exception.DoctorNotFoundException;
import com.flm.staff.exception.StaffNotFoundException;
import com.flm.staff.model.Specialization;
import com.flm.staff.model.Staff;
import com.flm.staff.model.StaffDetails;
import com.flm.staff.model.StaffType;
import com.flm.staff.security.JwtAuthService;
import com.flm.staff.service.StaffService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StaffServiceImpl implements StaffService{

	private final StaffRepository staffRepository;
	private final StaffDetailsRepository staffDetailsRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtAuthService jwtAuthService;
	
	@Override
	@Transactional
	public StaffDetailsDTO registerStaff(RegisterStaffDTO registerStaffDTO) {
		if(staffRepository.findByEmail(registerStaffDTO.getEmail()).isPresent()) throw new IllegalArgumentException("Email: "+registerStaffDTO.getEmail()+" is already registered.");
		if(staffRepository.findByPhoneNumber(registerStaffDTO.getPhoneNumber()).isPresent()) throw new IllegalArgumentException("Phone Number: "+registerStaffDTO.getPhoneNumber()+" is already registered.");

		Staff staff = StaffBuilder.buildStaffUsingRegisterStaffDTO(registerStaffDTO);
		Staff registeredStaffDetails = staffRepository.save(staff);
		log.info("Staff registered successfully");
		
		if(registeredStaffDetails.getStaffType() == StaffType.DOCTOR || registeredStaffDetails.getSpecialization() == Specialization.RECEPTIONIST) {
			log.info("Sending notification to registered staff user");
			sendNotification(registeredStaffDetails);
		}
		
		return StaffDTOBuilder.buildStaffDetailsDTOUsingStaff(registeredStaffDetails);
	}
	
	private void sendNotification(Staff staff) {
		String tempPassword = StaffBuilder.getPlainPassword();
		EmailRequestDto emailReq = new EmailRequestDto();
		emailReq.setTo(staff.getStaffDetails().getEmail());
		emailReq.setBody("<h1>Registered Successfully!</h1><p><strong>Temporary Password: </strong>"+tempPassword+"</p>");
		emailReq.setSubject("Welcome to MedSync");
		
		try {
			log.info("Use external service to send emails");
			log.info("Email request details to : {}",emailReq.getTo()," with subject: {}",emailReq.getSubject());
			log.info("Email Body {}",emailReq.getBody());
		} catch (Exception e) {
			log.error("Sending notification failed: {}", e.getMessage());
			e.printStackTrace();
		} finally {
			StaffBuilder.clearPlainPassword();
		}
	}

	@Override
	@Transactional
	public StaffDetailsDTO updateStaff(String staffId, RegisterStaffDTO registerStaffDTO) {
		Optional<Staff> optional = findStaffByStaffId(staffId);
		Staff staff = optional.orElseThrow(() -> new StaffNotFoundException("Staff ID: "+staffId+" not found."));
		log.info("Staff user found");
		boolean existsByPhoneNumberAndIdNot = staffRepository.existsByPhoneNumberAndStaffIdNot(registerStaffDTO.getPhoneNumber(), staff.getStaffId());
		if(existsByPhoneNumberAndIdNot) throw new IllegalArgumentException("Phone Number "+registerStaffDTO.getPhoneNumber()+" is already registered.");
		
		boolean emailTakenBySomeoneElse = staffRepository.isEmailTakenBySomeoneElse(registerStaffDTO.getEmail(), staff.getStaffId());
		if(emailTakenBySomeoneElse) throw new IllegalArgumentException("Email "+registerStaffDTO.getEmail()+" is already registered.");
		
		Staff updatedStaffDetails = StaffBuilder.updateStaffUsingRegisterStaffDTO(staff, registerStaffDTO);
		Staff updatedStaff = staffRepository.save(updatedStaffDetails);
		log.info("Staff user is updated successfully");
		return StaffDTOBuilder.buildStaffDetailsDTOUsingStaff(updatedStaff);
	}

	@Override
	public StaffDetailsDTO getStaffByStaffId(String staffId) {
		Optional<Staff> optional = findStaffByStaffId(staffId);
		Staff staff = optional.orElseThrow(() -> new StaffNotFoundException("Staff ID: "+staffId+" not found."));
		log.info("Staff user found, and update operation is successful");
		return StaffDTOBuilder.buildStaffDetailsDTOUsingStaff(staff);
	}

	@Override
	public List<StaffDetailsDTO> getStaffByStaffName(String name) {
		List<Staff> staffList = staffRepository.findStaffByName(name);
		log.info("Getting staff users by name: {}", name);
		return staffList
				.stream()
				.map(StaffDTOBuilder::buildStaffDetailsDTOUsingStaff)
				.toList();
	}

	@Override
	@Transactional
	public String deleteStaffByStaffId(String staffId) {
		Optional<Staff> optional = findStaffByStaffId(staffId);
		Staff staff = optional.orElseThrow(() -> new StaffNotFoundException("Staff ID: "+staffId+" not found."));
		staff.setIsEmployeeActive(false);
		staff.setCanLogin(false);
		Staff updatedStaff = staffRepository.save(staff);
		String fullName = new StringBuilder().append(updatedStaff.getFirstname()).append(updatedStaff.getLastname()).toString();
		log.info("deleted staff user");
		return fullName;
	}

	@Override
	public LoginResponse login(LoginRequest request) {
		String email = request.email().trim().toLowerCase();
		StaffDetails staffDetails = staffDetailsRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
		
		if(!passwordEncoder.matches(request.password(), staffDetails.getPassword())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
		}
		
		Staff staff = staffRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
		
		if(! (staff.getIsEmployeeActive() || staff.getCanLogin()) ) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Staff is not allowed to login");
		}
		
		String role = staff.getRole() != null ? staff.getRole().toUpperCase() : "USER";
		
		log.info("Login - Staff ID: {}", staff.getStaffId());
	    log.info("Login - Original Role: {}", staff.getRole());
	    log.info("Login - Role for Token: {}",  role);
	    
	    String token = jwtAuthService.generateToken(staff.getStaffId(), role);
		
		Boolean requiredPasswordReset = staffDetails.getRequiredPasswordReset();
		
		return new LoginResponse(token, 3600000L, staff.getRole(), staff.getStaffId(), requiredPasswordReset);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<StaffDetailsDTO> getAllStaff(Pageable pageable) {
		Page<Staff> allStaff = staffRepository.findAllWithDetailsAndAddress(pageable);
		log.info("Returning all staff details from application");
		return allStaff.map(StaffDTOBuilder::buildStaffDetailsDTOUsingStaff);
	}

	@Override
	@Transactional(readOnly = true)
	public String getDoctorName(String doctorId) {
		Optional<Staff> optional = findStaffByStaffId(doctorId);
		Staff doctor = optional.orElseThrow(() -> new StaffNotFoundException("No staff user found with Id: "+doctorId));
		if(StaffType.NON_DOCTOR.equals(doctor.getStaffType())) throw new DoctorNotFoundException("No doctor found with Id: "+doctorId);
		log.info("Doctor found");
		return doctor.getFirstname()+" "+doctor.getLastname();
	}

	@Override
	@Transactional(readOnly = true)
	public String getSpecializationByDoctorId(String doctorId) {
		Optional<Staff> optional = findStaffByStaffId(doctorId);
		Staff doctor = optional.orElseThrow(() -> new StaffNotFoundException("No staff user found with Id: "+doctorId));
		if(StaffType.NON_DOCTOR.equals(doctor.getStaffType())) throw new DoctorNotFoundException("No doctor found with Id: "+doctorId);
		log.info("found doctor's specialization: {}", doctor.getSpecialization());
		return doctor.getSpecialization().toString();
	}

	@Override
	@Transactional
	public boolean resetPassword(ResetPasswordRequest request) {
		String email = request.email();
		StaffDetails staff = staffDetailsRepository.findByEmail(email).orElseThrow(() -> new StaffNotFoundException("Staff with email: "+email+" not found."));
		staff.setPassword(passwordEncoder.encode(request.newPassword()));
		staff.setResetOtp(null);
		staff.setOtpExpiryTime(null);
		staff.setRequiredPasswordReset(false);
		staffDetailsRepository.save(staff);
		return true;
	}
	
	private Optional<Staff> findStaffByStaffId(String id) {
		Optional<Staff> optional = staffRepository.findById(id);
		return optional;
	}
}
