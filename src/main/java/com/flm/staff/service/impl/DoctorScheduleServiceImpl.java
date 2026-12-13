package com.flm.staff.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.flm.staff.exception.DoctorUnavailableException;
import com.flm.staff.exception.StaffNotFoundException;
import com.flm.staff.model.DoctorSchedule;
import com.flm.staff.model.Staff;
import com.flm.staff.model.StaffType;
import com.flm.staff.service.DoctorScheduleService;
import com.flm.staff.dao.DoctorScheduleRepository;
import com.flm.staff.dao.StaffRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorScheduleServiceImpl implements DoctorScheduleService {

	private final DoctorScheduleRepository doctorScheduleRepository;
	private final StaffRepository staffRepository;
	
	@Override
	public String markAvailability(String staffId, List<LocalDate> dates) {
		
		if(dates == null || dates.isEmpty()) {
			log.error("No input date was provided {} for staff {}", dates, staffId);
			throw new IllegalArgumentException("Please provide at least one date");
		}
		
		Staff staff = staffRepository.findById(staffId).orElseThrow(() -> new StaffNotFoundException("Staff with ID: "+staffId+" not found."));
		if(!StaffType.DOCTOR.equals(staff.getStaffType())) {
			log.error("Staff Id {} is not a doctor", staffId);
			throw new IllegalArgumentException("Staff with ID: "+staffId+" is not a doctor");
		}
		
		LocalDate today = LocalDate.now();
		List<LocalDate> invalidDates = new ArrayList<>();
	    List<LocalDate> processedDates = new ArrayList<>();

	    for (LocalDate date : dates) {
	        if (date.isBefore(today)) {
	        	invalidDates.add(date);
	        }
	    }
	    
	    if(!invalidDates.isEmpty()) {
	    	log.error("Past dates were sent {}", invalidDates);
	    	throw new IllegalArgumentException("Cannot mark availability for past dates: " + invalidDates);
	    }
	    
	 // Remove unavailable entries for these dates (making doctor available)
	    for (LocalDate date : dates) {
	        Optional<DoctorSchedule> existingSchedule = 
	                doctorScheduleRepository.findByStaff_StaffIdAndUnavailableDate(staffId, date);
	        
	        if (existingSchedule.isPresent()) {
	            doctorScheduleRepository.delete(existingSchedule.get());
	            processedDates.add(date);
	        }
	    }
	    
	    if(processedDates.isEmpty()) return "Doctor is already available on all selected dates";
		
		return "Doctor marked available for " + processedDates.size() + " date(s)";
	}

	@Override
	public List<LocalDate> markUnavailbility(String staffId, List<LocalDate> dates) {
		
		if(dates == null || dates.isEmpty()) {
			log.error("No input date was provided {} for staff {}", dates, staffId);
			throw new IllegalArgumentException("Please provide at least one date");
		}
		
		Staff staff = staffRepository.findById(staffId).orElseThrow(() -> new StaffNotFoundException("Staff with ID: "+staffId+" not found."));
		if(!StaffType.DOCTOR.equals(staff.getStaffType())) {
			log.error("Staff Id {} is not a doctor", staffId);
			throw new IllegalArgumentException("Staff with ID: "+staffId+" is not a doctor");
		}
		
		LocalDate today = LocalDate.now();
	    List<DoctorSchedule> listOfSchedules = new ArrayList<>();
	    List<LocalDate> addedDates = new ArrayList<>();
	    List<LocalDate> skippedPastDates = new ArrayList<>();
	    List<LocalDate> alreadyMarkedDates = new ArrayList<>();
	    
	    for (LocalDate unavailableDate : dates) {
	    	if (unavailableDate.isBefore(today)) {
			    skippedPastDates.add(unavailableDate);
			    continue;
			}
	    	
	    	if (!doctorScheduleRepository.existsByStaffAndUnavailableDate(staff, unavailableDate)) {
				DoctorSchedule schedule = DoctorSchedule.builder()
				        .staff(staff)
				        .unavailableDate(unavailableDate)
						.build();

				listOfSchedules.add(schedule);
				addedDates.add(unavailableDate);
			} else {
			    alreadyMarkedDates.add(unavailableDate);
			}
		}
	    
	    if (listOfSchedules.isEmpty()) {
		    String message = "No new unavailable dates were added.";
		    if (!skippedPastDates.isEmpty()) {
		        message += " Past dates were skipped.";
		    }
		    if (!alreadyMarkedDates.isEmpty()) {
		        message += " Some dates were already marked unavailable.";
		    }
		    log.error(message);
			throw new DoctorUnavailableException(message);
		}

		doctorScheduleRepository.saveAll(listOfSchedules);

		return addedDates;
	}

	@Override
	public boolean checkDoctorAvailabilityOnDate(String staffId, String date) {
		log.info("Checking doctor availability {} {}", staffId, date);
		Staff staff = staffRepository.findById(staffId).orElseThrow(() -> new StaffNotFoundException("Staff with ID: "+staffId+" not found."));
		log.info("Staff {}", staff);
		if(!StaffType.NON_DOCTOR.equals(staff.getStaffType())) throw new IllegalArgumentException("Staff with ID: "+staffId+"is not a doctor.");
		
		return !doctorScheduleRepository.existsByStaffAndUnavailableDate(staff, LocalDate.parse(date));
	}

	@Override
	public List<LocalDate> getDoctorUnavailableDates(String doctorId) {
		Staff staff = staffRepository.findById(doctorId).orElseThrow(() -> new StaffNotFoundException("Staff with ID: "+doctorId+" not found."));
		if(!StaffType.DOCTOR.equals(staff.getStaffType())) {
			log.error("Staff Id {} is not a doctor", doctorId);
			throw new IllegalArgumentException("Staff with ID: "+doctorId+" is not a doctor");
		}
		
		List<DoctorSchedule> doctorSchedules = doctorScheduleRepository.findByStaff_StaffId(doctorId);
		
		LocalDate today = LocalDate.now();
		return doctorSchedules.stream()
				.map(DoctorSchedule::getUnavailableDate)
				.filter(date -> !date.isBefore(today))
				.sorted()
				.toList();
	}

}
