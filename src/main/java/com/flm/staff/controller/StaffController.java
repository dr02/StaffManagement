package com.flm.staff.controller;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.flm.staff.dto.LoginRequest;
import com.flm.staff.dto.LoginResponse;
import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.ResetPasswordRequest;
import com.flm.staff.dto.StaffDetailsDTO;
import com.flm.staff.service.StaffService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
@Tag(name = "Staff Management", description = "APIs for registering, managing hospital staff")
public class StaffController {
	private final StaffService staffService;
	
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	@PostMapping("/register")
	@Operation(
			summary = "Register new staff user to the system.",
			description = "Creates a new doctor or non-doctor staff profile along with address details. Requires ADMIN role."
			)
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Staff registered successfully"),
		@ApiResponse(responseCode = "409", description = "If phone number or email already registered")
	})
	public ResponseEntity<StaffDetailsDTO> registerNewStaffUser(@RequestBody @Valid RegisterStaffDTO registerStaffDTO) {
		StaffDetailsDTO staffDetails = staffService.registerStaff(registerStaffDTO);
		
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{staffId}")
				.buildAndExpand(staffDetails.getStaffId())
				.toUri();
				
		return ResponseEntity.created(location).body(staffDetails);
	}
	
	@GetMapping()
	@Operation(summary = "Returns all staff members present in the system")
	@ApiResponse(responseCode = "200", description = "All staff users details will be returned successfully")
	public ResponseEntity<Page<StaffDetailsDTO>> getAllStaffDetails(@PageableDefault(size = 20, sort="staffId") Pageable pageable) {
		Page<StaffDetailsDTO> allStaff = staffService.getAllStaff(pageable);
		return ResponseEntity.ok(allStaff);
	}
	
	@PostMapping("/auth/login")
	@Operation(summary = "Performs user login")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Login is successful"),
		@ApiResponse(responseCode = "401", description = "Invalid email or password"),
		@ApiResponse(responseCode = "403", description = "Staff has no access and forbidden to access the resource")
	})
	public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
		LoginResponse response = staffService.login(loginRequest);
		return ResponseEntity.ok(response);
	}
	
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	@PutMapping("/update/{staffId}")
	@Operation(summary = "Updates existing staff user")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Update operation is successful"),
		@ApiResponse(responseCode = "404", description = "User not found")
	})
	public ResponseEntity<StaffDetailsDTO> updateStaff(@PathVariable String staffId, @RequestBody @Valid RegisterStaffDTO registerStaffDTO) {
		StaffDetailsDTO updatedStaffDetailsDTO = staffService.updateStaff(staffId, registerStaffDTO);
		return new ResponseEntity<StaffDetailsDTO>(updatedStaffDetailsDTO, HttpStatus.NO_CONTENT);
	}
	
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	@DeleteMapping("/resign/{staffId}")
	@Operation(summary = "Deleting an user from the application")
	public ResponseEntity<String> deleteStaff(@PathVariable String staffId) {
		String deletedStaffName = staffService.deleteStaffByStaffId(staffId);
		return ResponseEntity.ok(deletedStaffName);
	}
	
	@GetMapping("/{staffId}")
	@Operation(summary = "Returns staff using staff ID")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Successfully returned requested staff user"),
		@ApiResponse(responseCode = "404", description = "User not found")
	})
	public ResponseEntity<StaffDetailsDTO> getStaffByStaffId(@PathVariable String staffId) {
		StaffDetailsDTO staffDetailsDTO = staffService.getStaffByStaffId(staffId);
		return ResponseEntity.ok(staffDetailsDTO);
	}
	
	@GetMapping("/searchByStaffName")
	@Operation(summary = "Get staff user using firstname or lastname or fullname")
	public ResponseEntity<List<StaffDetailsDTO>> getStaffByStaffName(@RequestParam String name) {
		List<StaffDetailsDTO> staffList = staffService.getStaffByStaffName(name);
		return ResponseEntity.ok(staffList);
	}
	
	@GetMapping("/test-auth")
	@Operation(summary = "Authenticating user")
	public ResponseEntity<String> testAuth() {
		@Nullable
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String authorities = auth.getAuthorities().stream()
				.map(a -> a.getAuthority()).collect(Collectors.joining(", "));
		
		return ResponseEntity.ok("Authenticated as: "+auth.getName()+" with authorities: "+authorities);
	}
	
	@GetMapping("/doctor-name/{doctorId}")
	@Operation(summary = "Get doctor name using ID")
	public ResponseEntity<String> getDoctorName(@PathVariable String doctorId) {
		return ResponseEntity.ok(staffService.getDoctorName(doctorId));
	}
	
	@GetMapping("/specialization/{doctorId}")
	@Operation(summary = "Get doctor specialization using ID")
	public ResponseEntity<String> getSpecialization(@PathVariable String doctorId) {
		return ResponseEntity.ok(staffService.getSpecializationByDoctorId(doctorId));
	}
	
	@PostMapping("/reset-password")
	@Operation(summary = "Reset user's password")
	public ResponseEntity<String> resetUserPassword(@RequestBody ResetPasswordRequest request) {
		staffService.resetPassword(request);
		return ResponseEntity.ok("Password reset successfully.");
	}
}
