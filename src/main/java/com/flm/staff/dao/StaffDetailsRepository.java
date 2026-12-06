package com.flm.staff.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flm.staff.model.StaffDetails;

public interface StaffDetailsRepository extends JpaRepository<StaffDetails, Long>{
	Optional<StaffDetails> findByEmail(String email);
}
