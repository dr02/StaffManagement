package com.flm.staff.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class StaffServiceGlobalExceptionHandler {
	@ExceptionHandler(DoctorNotFoundException.class)
	public ResponseEntity<String> handleDoctorNotFoundException(DoctorNotFoundException ex) {
		log.error("Doctor not found: ", ex);
		return new ResponseEntity<String>(ex.getMessage(), HttpStatusCode.valueOf(404));
	}
	
	@ExceptionHandler(StaffNotFoundException.class)
	public ResponseEntity<String> handleStaffNotFoundException(StaffNotFoundException ex) {
		log.error("Staff not found: ", ex);
		return new ResponseEntity<String>(ex.getMessage(), HttpStatusCode.valueOf(404));
	}
	
	@ExceptionHandler(DoctorUnavailableException.class)
	public ResponseEntity<String> handleDoctorUnavailableException(DoctorUnavailableException ex) {
		log.error("Doctor unavailable: {}", ex.getMessage());
		return new ResponseEntity<String>(ex.getMessage(), HttpStatusCode.valueOf(409));
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
		log.error("Invalid details was caught: {}", ex.getMessage());
		return new ResponseEntity<String>(ex.getMessage(), HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler(InvalidEmailException.class)
	public ResponseEntity<String> handleInvalidEmailException(InvalidEmailException ex) {
		log.error("invalida email was shared: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
		log.error("Input request validations failed: {}", errors);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
	}
	
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
	}
	
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<String> handleIllegalStateException(IllegalStateException ex) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
	}
}
