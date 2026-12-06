package com.flm.staff.utils;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.flm.staff.dao.StaffRepository;

@Component
public class StaffIdGenerator {
	private final StaffRepository staffRepository;
	
	public StaffIdGenerator(@Lazy StaffRepository staffRepository) {
		this.staffRepository = staffRepository;
	}

	public String generateNextStaffId() {
		String lastStaffId = staffRepository.findLastStaffId();
		int nextNumber = 1;
		
		if(lastStaffId != null && lastStaffId.startsWith("FLM-")) {
			String numberPart = lastStaffId.substring(4);
			nextNumber = Integer.parseInt(numberPart) + 1;
			return String.format("FLM-%05d", nextNumber);
		}
		return String.format("FLM-%05d", nextNumber);
	}
	
}
