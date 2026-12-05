package com.flm.staff.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.StaffAddressDTO;
import com.flm.staff.dto.StaffDetailsDTO;
import com.flm.staff.model.Specialization;
import com.flm.staff.model.Staff;
import com.flm.staff.model.StaffAddress;
import com.flm.staff.model.StaffDetails;
import com.flm.staff.model.StaffType;
import com.flm.staff.security.JwtAuthService;
import com.flm.staff.service.StaffService;

@WebMvcTest(StaffController.class)
class StaffControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private ObjectMapper objMapper;
	
	@MockitoBean
	private JwtAuthService jwtAuthService;
	
	@MockitoBean
	private StaffService staffService;
	
	private Staff staffData;
	private RegisterStaffDTO registerStaffDTO;
	private StaffDetailsDTO staffDetailsDTO;
	
	@BeforeEach
	void loadData() {
		staffData = Staff.builder()
				.canLogin(true)
				.dateOfJoining(LocalDate.now())
				.experienceInYears(4)
				.firstname("John")
				.lastname("doe")
				.gender("male")
				.isEmployeeActive(true)
				.phoneNumber("+1 599123")
				.role("helpdesk")
				.specialization(Specialization.RECEPTIONIST)
				.staffId("20250204000000")
				.staffDetails(StaffDetails.builder().email("john.tester@test.com").password("").requiredPasswordReset(false).resetOtp(false).staffDetailsId(90l).build())
				.staffAddress(StaffAddress.builder().city("test").country("US").landmark("test").pincode("123").staffAddressId(98L).state("test").build())
				.staffType(StaffType.NON_DOCTOR)
				.build();
		
		registerStaffDTO = RegisterStaffDTO.builder()
				.dateOfJoining(LocalDate.parse("2026-11-30"))
				.email("john.tester@test.com")
				.experienceInYears(4)
				.firstName("john")
				.lastName("doe")
				.gender("male")
				.phoneNumber("+1 599123")
				.role("helpdesk")
				.specialization(Specialization.RECEPTIONIST)
				.staffAddressDTO(StaffAddressDTO.builder().city("test").country("US").landmark("test").pincode("123").state("test").build())
				.staffType(StaffType.NON_DOCTOR)
				.build();
		
		staffDetailsDTO = StaffDetailsDTO.builder()
				.canLogin(true)
				.dateOfJoining(LocalDate.parse("2026-11-30"))
				.email("john.tester@test.com")
				.experienceInYears(4)
				.firstName("john")
				.lastName("doe")
				.gender("male")
				.isEmployeeActive(true)
				.phoneNumber("+1 599123")
				.role("helpdesk")
				.staffType(StaffType.NON_DOCTOR)
				.staffId("20250204000000")
				.specialization(Specialization.RECEPTIONIST)
				.staffAddressDTO(StaffAddressDTO.builder().city("test").country("US").landmark("test").pincode("123").state("test").build())
				.build();
	}
	

	@Test
	@WithMockUser(roles = "ADMIN")
	void registerStaffUserSuccessfully() throws Exception {
		given(staffService.registerStaff(any(RegisterStaffDTO.class))).willReturn(staffDetailsDTO);
		
		mockMvc.perform(post("/register")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objMapper.writeValueAsString(registerStaffDTO)))
		.andDo(print())
		.andExpect(status().isCreated());
	}

}
