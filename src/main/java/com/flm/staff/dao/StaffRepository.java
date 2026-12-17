package com.flm.staff.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.flm.staff.model.Staff;

public interface StaffRepository extends JpaRepository<Staff, String>{
	@Query("SELECT s FROM Staff s WHERE "
			+ "(:name IS NULL OR :name = '') OR "
			+ "LOWER(s.firstname) LIKE LOWER(CONCAT('%',:name,'%')) OR "
			+ "LOWER(s.lastname) LIKE LOWER(CONCAT('%',:name,'%')) OR "
			+ "LOWER(CONCAT(s.firstname,' ',s.lastname)) LIKE LOWER(CONCAT('%',:name,'%'))" )
	List<Staff> findStaffByName(String name);
	
	@Query(value = "SELECT s FROM Staff s LEFT JOIN FETCH s.staffAddress LEFT JOIN FETCH s.staffDetails", countQuery = "SELECT COUNT(s) FROM Staff s")
	Page<Staff> findAllWithDetailsAndAddress(Pageable pageable);
	
	boolean existsByPhoneNumberAndStaffIdNot(String phoneNumber, String staffId);
	
	@Query("SELECT COUNT(s)>0 FROM Staff s WHERE s.staffDetails.email = :email AND s.staffId != :id")
	boolean isEmailTakenBySomeoneElse(@Param("email") String email, @Param("id") String id);
	
	@Query("SELECT s.staffId FROM Staff s WHERE s.staffId LIKE 'FLM-%' ORDER BY s.staffId DESC LIMIT 1")
	String findLastStaffId();
	
	Optional<Staff> findByEmail(String email);
	
	Optional<Staff> findByPhoneNumber(String phoneNumber);
	
	List<Staff> findByisEmployeeActiveTrue();
	
	Optional<Staff> findByStaffId(String staffId);
}
