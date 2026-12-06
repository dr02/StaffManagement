package com.flm.staff.utils;

import org.springframework.stereotype.Component;

import com.flm.staff.model.Staff;

import jakarta.persistence.PrePersist;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class StaffEntityListerner {

	private final StaffIdGenerator staffIdGenerator;
	
	@PrePersist
	public void generateStaffId(Staff staff) {
		if (staff.getStaffId() == null || staff.getStaffId().isEmpty()) {
			staff.setStaffId(staffIdGenerator.generateNextStaffId());
		}
	}
}
