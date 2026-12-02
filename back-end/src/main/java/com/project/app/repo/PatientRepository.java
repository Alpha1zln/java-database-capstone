// This tells Java which folder package this repository file belongs to inside our backend project
package com.project.back_end.repo;

// This imports our Patient database entity so Spring Data JPA knows which table to query
import com.project.back_end.models.Patient;

// This imports JpaRepository which automatically provides CRUD operations like save, find, and delete
import org.springframework.data.jpa.repository.JpaRepository;

// This imports @Repository to register this interface as a Spring Data JPA component
import org.springframework.stereotype.Repository;

// Marks this interface as a Spring-managed repository for accessing Patient table data
@Repository

// Extending JpaRepository gives us automatic CRUD functionality for Patient entities with Long IDs
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Automatically generates a SQL query to find one Patient by their registered email address
    Patient findByEmail(String email);

    // Automatically generates a SQL query to find a Patient matching either their email OR phone number
    Patient findByEmailOrPhone(String email, String phone);

// Close the PatientRepository interface
}
