package com.flm.staff.service;

import java.util.List;

import com.flm.staff.dto.LoginRequest;
import com.flm.staff.dto.LoginResponse;
import com.flm.staff.dto.RegisterStaffDTO;
import com.flm.staff.dto.ResetPasswordRequest;
import com.flm.staff.dto.StaffDetailsDTO;

public interface StaffService {
	StaffDetailsDTO registerStaff(RegisterStaffDTO registerStaffDTO);
	StaffDetailsDTO updateStaff(String staffId, RegisterStaffDTO registerStaffDTO);
	StaffDetailsDTO getStaffByStaffId(String staffId);
	List<StaffDetailsDTO> getStaffByStaffName(String name);
	String deleteStaffByStaffId(String staffId);
	LoginResponse login(LoginRequest request);
	List<StaffDetailsDTO> getAllStaff();
	String getDoctorName(String doctorId);
	String getSpecializationByDoctorId(String doctorId);
	boolean resetPassword(ResetPasswordRequest request);
}
