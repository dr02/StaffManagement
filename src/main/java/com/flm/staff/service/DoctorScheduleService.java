package com.flm.staff.service;

import java.time.LocalDate;
import java.util.List;

public interface DoctorScheduleService {
	String markAvailability(String staffId, List<LocalDate> dates);
	List<LocalDate> markUnavailbility(String staffId, List<LocalDate> dates);
	boolean checkDoctorAvailabilityOnDate(String staffId, String date);
	List<LocalDate> getDoctorUnavailableDates(String doctorId);
}
