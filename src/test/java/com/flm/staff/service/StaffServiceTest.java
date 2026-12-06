package com.flm.staff.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.flm.staff.dao.StaffRepository;
import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.StaffAddressDTO;
import com.flm.staff.dto.StaffDetailsDTO;
import com.flm.staff.model.Specialization;
import com.flm.staff.model.Staff;
import com.flm.staff.model.StaffAddress;
import com.flm.staff.model.StaffDetails;
import com.flm.staff.model.StaffType;
import com.flm.staff.service.impl.StaffServiceImpl;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {
	@Mock
	private StaffRepository staffRepository;

	@InjectMocks
	private StaffServiceImpl staffService;
	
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
	@DisplayName("POST / Registering staff user successfully")
	void registerStaffSuccessful() throws Exception {
		given(staffRepository.save(any(Staff.class))).willReturn(staffData);
		
		StaffDetailsDTO dto = staffService.registerStaff(registerStaffDTO);
		assertNotNull(dto);
		assertEquals("John", dto.getFirstName());
		assertEquals("john.tester@test.com", dto.getEmail());
		assertTrue(dto.isCanLogin());
		then(staffRepository).should(times(1)).save(any(Staff.class));
	}
	
	@Test
	@DisplayName("POST / Thrwoing exception for register")
	void registerStaffShouldThrowException() {
		given(staffRepository.save(any(Staff.class))).willThrow(new IllegalArgumentException("Throwing exception"));
		
		assertThrows(IllegalArgumentException.class, () -> staffService.registerStaff(registerStaffDTO));
	}

}
