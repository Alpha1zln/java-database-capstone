// This tells Java which folder package this repository file 
// belongs to inside our backend project
package com.project.back_end.repo;

// This imports our Doctor database entity 
// so Spring Data JPA knows which table to query
import com.project.back_end.models.Doctor;

// This imports JpaRepository which gives us 
// built-in save, find, update, and delete database operations
import org.springframework.data.jpa.repository.JpaRepository;

// This imports @Query so we can write custom 
// pattern-matching searches for doctor names and specialties
import org.springframework.data.jpa.repository.Query;

// This imports @Param so Java method arguments safely plug into our custom query placeholders
import org.springframework.data.repository.query.Param;

// This imports @Repository to mark this interface as a 
// Spring Data JPA database component
import org.springframework.stereotype.Repository;

// This imports List so our search methods can return multiple matching doctors at once
import java.util.List;

// Marks this interface as a Spring-managed repository responsible for Doctor table queries
@Repository

// Extending JpaRepository gives us automatic CRUD methods for Doctor entities 
// with Long primary keys
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // Automatically generates a query to find one Doctor whose email address matches exactly
    Doctor findByEmail(String email);

    // Custom query using LIKE and CONCAT to find doctors whose name contains the typed text anywhere
    @Query("SELECT d FROM Doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")

    // Returns a list of doctors matching the partial name pattern
    List<Doctor> findByNameLike(@Param("name") String name);

    // Custom query matching partial doctor name and exact medical specialty, both ignoring uppercase/lowercase differences
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) AND LOWER(d.specialty) = LOWER(:specialty)")

    // Filters doctors by both partial name and medical specialty regardless of letter casing
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(

            // Connects the typed doctor name search string to :name
            @Param("name") String name,

            // Connects the selected specialty string to :specialty
            @Param("specialty") String specialty

    // Close findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase signature
    );

    // Automatically generates a case-insensitive query to find all doctors practicing a given specialty
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);

// Close the DoctorRepository interface
}