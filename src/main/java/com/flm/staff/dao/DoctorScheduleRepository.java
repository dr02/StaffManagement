package com.flm.staff.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.flm.staff.model.DoctorSchedule;
import com.flm.staff.model.Staff;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long>{
	
	@Query("SELECT ds.unavailableDate FROM DoctorSchedule ds WHERE ds.staff.staffId = :staffId")
	Set<LocalDate> getUnavailableDatesUsingStaffId(@Param("staffId") String staffId);
	
	boolean existsByStaffAndUnavailableDate(Staff staff, LocalDate date);
	
	Optional<DoctorSchedule> findByStaff_StaffIdAndUnavailableDate(String staffId, LocalDate unavailableDate);
	
	List<DoctorSchedule> findByStaff_StaffId(String doctorId);
}
