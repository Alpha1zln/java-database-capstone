// This tells Java which folder package this repository file belongs to inside our backend project
package com.project.back_end.repo;

// This imports our Prescription document class stored inside our MongoDB NoSQL database
import com.project.back_end.models.Prescription;

// This imports MongoRepository which gives us built-in CRUD operations tailored for MongoDB collections
import org.springframework.data.mongodb.repository.MongoRepository;

// This imports @Repository to mark this interface as a Spring Data database access component
import org.springframework.stereotype.Repository;

// This imports List so we can return all prescription documents linked to an appointment
import java.util.List;

// Marks this interface as a Spring Data repository for MongoDB operations
@Repository

// Extending MongoRepository gives us automatic CRUD methods for Prescription documents with String ObjectIds
public interface PrescriptionRepository extends MongoRepository<Prescription, String> {

    // Automatically generates a MongoDB query to fetch all prescriptions tied to a given appointment ID
    List<Prescription> findByAppointmentId(Long appointmentId);

// Close the PrescriptionRepository interface
}
