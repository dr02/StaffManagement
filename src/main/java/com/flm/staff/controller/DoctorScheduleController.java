package com.flm.staff.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.flm.staff.service.DoctorScheduleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/doctor-schedule")
@Tag(name = "Doctor Schedule Management", description = "APIs to mark doctor's availability and unavailability, and checking whether doctor is available or not")
public class DoctorScheduleController {
	private final DoctorScheduleService doctorScheduleService;
	
	@PostMapping("{doctorId}/markUnavailable")
	@Operation(summary = "For given date(s) mark doctor as unavailable")
	@ApiResponse(responseCode = "201", description = "Successfully marked as unavailable")
	public ResponseEntity<List<LocalDate>> markUnavailability(@PathVariable String doctorId, @RequestBody List<LocalDate> dates) {
		List<LocalDate> unavailableDates = doctorScheduleService.markUnavailbility(doctorId, dates);
		return ResponseEntity.status(HttpStatus.CREATED).body(unavailableDates);
	}
	
	@DeleteMapping("/markAvailable")
	@Operation(summary = "Making doctor available at given date(s)")
	public ResponseEntity<String> markAvailability(@RequestParam String staffId, @RequestBody List<LocalDate> dates) {
		String result = doctorScheduleService.markAvailability(staffId, dates);
		return ResponseEntity.ok(result);
	}
	
	@GetMapping("/is-doctor-available/{id}")
	@Operation(summary = "Checking doctor's availability at given date")
	public ResponseEntity<Boolean> checkDoctorAvailabilityOnDate(@PathVariable(name ="id") String staffId, @RequestParam String date) {
		boolean doctorAvailabilityOnDate = doctorScheduleService.checkDoctorAvailabilityOnDate(staffId, date);
		return ResponseEntity.ok(doctorAvailabilityOnDate);
	}
	
	@GetMapping("/{doctorId}/unavailable-dates")
	@Operation(summary = "Returning all future doctor's unavailable dates")
	public ResponseEntity<List<LocalDate>> getDoctorUnavailableDates(@PathVariable String doctorId) {
		List<LocalDate> unavailableDates = doctorScheduleService.getDoctorUnavailableDates(doctorId);
		return ResponseEntity.ok(unavailableDates);
	}
}
