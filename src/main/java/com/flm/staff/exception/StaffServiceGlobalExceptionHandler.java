package com.flm.staff.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.flm.staff.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class StaffServiceGlobalExceptionHandler {
	@ExceptionHandler(DoctorNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleDoctorNotFoundException(DoctorNotFoundException ex, HttpServletRequest request) {
		log.warn("Staff Service: Doctor not found | path {}, message {} ", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.NOT_FOUND, "Requested doctor was not found", request, null);
	}
	
	@ExceptionHandler(StaffNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleStaffNotFoundException(StaffNotFoundException ex, HttpServletRequest request) {
		log.warn("Staff Service: Staff not found | path {} message {} ", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.NOT_FOUND, "Requested staff user was not found", request, null);
	}
	
	@ExceptionHandler(DoctorUnavailableException.class)
	public ResponseEntity<ErrorResponse> handleDoctorUnavailableException(DoctorUnavailableException ex, HttpServletRequest request) {
		log.warn("Staff Service: Doctor unavailable | path {}, message {}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.CONFLICT, "Doctor will be unavailable", request, null);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
		log.warn("Illegal Argument Exception | path{} message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid input provided. Please check your request parameters.", request, null);
	}
	
	@ExceptionHandler(InvalidEmailException.class)
	public ResponseEntity<ErrorResponse> handleInvalidEmailException(InvalidEmailException ex, HttpServletRequest request) {
		log.warn("Staff Service invalid email was shared | path {}, message {}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid email was given", request, null);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
		log.warn("Staff Service: Input request validations failed : path:{} errors:{}", request.getRequestURI() ,errors);
		return buildResponse(HttpStatus.BAD_REQUEST, "Input validation failed", request, errors);
	}
	
	@ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Access denied | path={}, message={}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.FORBIDDEN, "You do not have permission to access this resource", request, null);
    }
	
	@ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Database constraint violation | path={}, cause={}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, "Duplicate record or invalid data reference", request, null);
    }
	
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
		log.error("RuntimeException | path {} message{}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexcepted internal error occured", request, null);
	}
	
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex, HttpServletRequest request) {
		log.warn("IllegalState Exception | path {}, message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.CONFLICT, "This action cannot be completed in the resource's current state.", request, null);
	}
	
	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, HttpServletRequest request, Map<String, String> fieldErrors) {
		// add trace id logic here
		ErrorResponse response = new ErrorResponse(
				LocalDateTime.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI(),
				null, // trace id yet to add
				fieldErrors
				);
		
		return ResponseEntity.status(status).body(response);
	}
}
