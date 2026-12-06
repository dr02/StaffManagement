package com.flm.staff.configurations;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.flm.staff.dao.StaffRepository;
import com.flm.staff.model.Specialization;
import com.flm.staff.model.Staff;
import com.flm.staff.model.StaffAddress;
import com.flm.staff.model.StaffDetails;
import com.flm.staff.model.StaffType;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Profile("!prod")
public class DataSeeder implements CommandLineRunner {

	private final StaffRepository staffRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) throws Exception {
		if (staffRepository.findByEmail("admin@flmhospitals.com").isEmpty()) {

			// Create super admin address
			StaffAddress adminAddress = StaffAddress.builder().landmark("Hospital Main Building").city("Mumbai")
					.state("Maharashtra").country("India").pincode("400001").build();

			// Create super admin details with hashed password
			StaffDetails adminDetails = StaffDetails.builder().email("admin@flmhospitals.com")
					.password(passwordEncoder.encode("Admin@123")).requiredPasswordReset(false).build();

			// Create super admin staff
			Staff superAdmin = Staff.builder().staffId("ADMIN001").firstname("Super").lastname("Admin").gender("Male")
					.phoneNumber("9999999999").staffType(StaffType.NON_DOCTOR).role("ADMIN").email("admin@flmhospitals.com")
					.specialization(Specialization.OTHERS).dateOfJoining(LocalDate.now()).experienceInYears(10)
					.canLogin(true).isEmployeeActive(true).staffAddress(adminAddress)
					.staffDetails(adminDetails).build();

			staffRepository.save(superAdmin);

			System.out.println("========================================");
			System.out.println("Super Admin Created Successfully!");
			System.out.println("Email: admin@flmhospitals.com");
			System.out.println("Password: Admin@123");
			System.out.println("Staff ID: ADMIN001");
			System.out.println("========================================");
		}

//Check if receptionist already exists
		if (staffRepository.findByEmail("receptionist@flmhospitals.com").isEmpty()) {

			// Create receptionist address
			StaffAddress receptionistAddress = StaffAddress.builder().landmark("Hospital Reception").city("Mumbai")
					.state("Maharashtra").country("India").pincode("400001").build();

			// Create receptionist details with hashed password
			StaffDetails receptionistDetails = StaffDetails.builder().email("receptionist@flmhospitals.com")
					.password(passwordEncoder.encode("Receptionist@123")).requiredPasswordReset(false).build();

			// Create receptionist staff
			Staff receptionist = Staff.builder().staffId("REC001").firstname("Front").lastname("Desk").gender("Female")
					.phoneNumber("9999999998").staffType(StaffType.NON_DOCTOR).role("RECEPTIONIST")
					.specialization(Specialization.RECEPTIONIST).dateOfJoining(LocalDate.now()).experienceInYears(2)
					.canLogin(true).isEmployeeActive(true).email("receptionist@flmhospitals.com")
					.staffAddress(receptionistAddress).staffDetails(receptionistDetails).build();

			staffRepository.save(receptionist);

			System.out.println("========================================");
			System.out.println("Receptionist Created Successfully!");
			System.out.println("Email: receptionist@flmhospitals.com");
			System.out.println("Password: Receptionist@123");
			System.out.println("Staff ID: REC001");
			System.out.println("========================================");
		}
	}

}
