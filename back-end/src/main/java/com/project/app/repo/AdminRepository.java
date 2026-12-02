// This tells Java which folder package this repository file 
// belongs to inside our backend project
package com.project.back_end.repo;

// This imports our Admin database table model 
// so Spring Data JPA knows which table to query
import com.project.back_end.models.Admin;

// This imports JpaRepository which automatically gives us ready-made 
// save, find, update, and delete database methods
import org.springframework.data.jpa.repository.JpaRepository;

// This imports @Repository to tell Spring Boot that this interface 
// talks directly to our MySQL database
import org.springframework.stereotype.Repository;

// This annotation marks this interface as a 
// Spring-managed database repository component
@Repository

// Extending JpaRepository gives us full CRUD power for Admin entities with 
// Long ID primary keys
public interface AdminRepository extends JpaRepository<Admin, Long> {

    // Automatically generates a SQL query to look up an Admin record matching the given username
    Admin findByUsername(String username);

// Close the AdminRepository interface
}
