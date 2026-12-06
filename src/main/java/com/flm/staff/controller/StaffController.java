package com.flm.staff.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.flm.staff.dto.LoginRequest;
import com.flm.staff.dto.LoginResponse;
import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.ResetPasswordRequest;
import com.flm.staff.dto.StaffDetailsDTO;
import com.flm.staff.service.StaffService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
public class StaffController {
	private final StaffService staffService;
	
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	@PostMapping("/register")
	public ResponseEntity<StaffDetailsDTO> registerNewStaffUser(@RequestBody RegisterStaffDTO registerStaffDTO) {
		StaffDetailsDTO staffDetails = staffService.registerStaff(registerStaffDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(staffDetails);
	}
	
	@GetMapping()
	public ResponseEntity<List<StaffDetailsDTO>> getAllStaffDetails() {
		List<StaffDetailsDTO> allStaff = staffService.getAllStaff();
		return ResponseEntity.ok(allStaff);
	}
	
	@PostMapping("/auth/login")
	public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
		LoginResponse response = staffService.login(loginRequest);
		return ResponseEntity.ok(response);
	}
	
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	@PutMapping("/update/{staffId}")
	public ResponseEntity<StaffDetailsDTO> updateStaff(@PathVariable String staffId, @RequestBody RegisterStaffDTO registerStaffDTO) {
		StaffDetailsDTO updatedStaffDetailsDTO = staffService.updateStaff(staffId, registerStaffDTO);
		return new ResponseEntity<StaffDetailsDTO>(updatedStaffDetailsDTO, HttpStatus.NO_CONTENT);
	}
	
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	@DeleteMapping("/resign/{staffId}")
	public ResponseEntity<String> deleteStaff(@PathVariable String staffId) {
		String deletedStaffName = staffService.deleteStaffByStaffId(staffId);
		return ResponseEntity.ok(deletedStaffName);
	}
	
	@GetMapping("/{staffId}")
	public ResponseEntity<StaffDetailsDTO> getStaffByStaffId(@PathVariable String staffId) {
		StaffDetailsDTO staffDetailsDTO = staffService.getStaffByStaffId(staffId);
		return ResponseEntity.ok(staffDetailsDTO);
	}
	
	@GetMapping("/searchByStaffName")
	public ResponseEntity<List<StaffDetailsDTO>> getStaffByStaffName(@RequestParam String name) {
		List<StaffDetailsDTO> staffList = staffService.getStaffByStaffName(name);
		return ResponseEntity.ok(staffList);
	}
	
	@GetMapping("/test-auth")
	public ResponseEntity<String> testAuth() {
		@Nullable
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String authorities = auth.getAuthorities().stream()
				.map(a -> a.getAuthority()).collect(Collectors.joining(", "));
		
		return ResponseEntity.ok("Authenticated as: "+auth.getName()+" with authorities: "+authorities);
	}
	
	@GetMapping("/getDoctorName/{doctorId}")
	public ResponseEntity<String> getDoctorName(@PathVariable String doctorId) {
		return ResponseEntity.ok(staffService.getDoctorName(doctorId));
	}
	
	@GetMapping("/getSpecialization/{doctorId}")
	public ResponseEntity<String> getSpecialization(@PathVariable String doctorId) {
		return ResponseEntity.ok(staffService.getSpecializationByDoctorId(doctorId));
	}
	
	@PostMapping("/reset-password")
	public ResponseEntity<String> resetUserPassword(@RequestBody ResetPasswordRequest request) {
		staffService.resetPassword(request);
		return ResponseEntity.ok("Password reset successfully.");
	}
}
