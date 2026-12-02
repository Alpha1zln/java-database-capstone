// This tells Java which folder package this prescription service belongs to
package com.project.back_end.services;

// This imports our Prescription document class stored inside MongoDB
import com.project.back_end.models.Prescription;

// This imports PrescriptionRepository so we can save and look up prescriptions in MongoDB
import com.project.back_end.repo.PrescriptionRepository;

// This imports HttpStatus so we can return clean web status codes like 201 Created or 500 Error
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so we can wrap both HTTP status codes and JSON data in our reply
import org.springframework.http.ResponseEntity;

// This imports @Service to tell Spring Boot this class holds business logic for prescriptions
import org.springframework.stereotype.Service;

// This imports HashMap to construct JSON key-value reply maps easily
import java.util.HashMap;

// This imports List so we can check existing prescriptions linked to an appointment
import java.util.List;

// This imports Map to define return types for JSON response messages
import java.util.Map;

// Marks this class as a Spring-managed business logic service for prescriptions
@Service

// Handles creating new prescriptions and retrieving existing prescriptions from MongoDB
public class PrescriptionService {

    // Stores a reference to our MongoDB prescription database repository
    private final PrescriptionRepository prescriptionRepository;

    // Constructor injection: Spring passes PrescriptionRepository automatically when creating this service
    public PrescriptionService(PrescriptionRepository prescriptionRepository) {

        // Save the injected prescription repository into our field
        this.prescriptionRepository = prescriptionRepository;

    // Close the constructor
    }

    // Saves a new prescription into MongoDB after ensuring no duplicate exists for the same appointment
    public ResponseEntity<Map<String, String>> savePrescription(Prescription prescription) {

        // Create an empty map to build our JSON message response
        Map<String, String> response = new HashMap<>();

        // Wrap database work in try-catch to safely catch any MongoDB connection errors
        try {

            // Check MongoDB to see if a prescription already exists for this appointment ID
            List<Prescription> existing = prescriptionRepository.findByAppointmentId(prescription.getAppointmentId());

            // If a prescription was already created for this appointment, stop and reject duplicates
            if (existing != null && !existing.isEmpty()) {

                // Add a clear warning message explaining why we refused to save twice
                response.put("message", "Prescription already exists for this appointment.");

                // Return 400 Bad Request status along with the duplicate warning message
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

            // Close duplicate check
            }

            // Save the brand new prescription document into our MongoDB collection
            prescriptionRepository.save(prescription);

            // Put a friendly confirmation message into the response body
            response.put("message", "Prescription saved");

            // Return 201 Created status confirming the prescription was stored
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        // Catch any unexpected database or server errors
        } catch (Exception e) {

            // Put a safe generic error message into the response body
            response.put("message", "Error saving prescription: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close savePrescription
    }

    // Retrieves prescriptions associated with a specific appointment ID from MongoDB
    public ResponseEntity<Map<String, Object>> getPrescription(Long appointmentId) {

        // Create an empty map to hold the prescription details or error message
        Map<String, Object> response = new HashMap<>();

        // Wrap database lookup in try-catch to guard against unexpected server errors
        try {

            // Query MongoDB for all prescription documents matching this appointment ID
            List<Prescription> prescriptions = prescriptionRepository.findByAppointmentId(appointmentId);

            // Place the found prescriptions list inside the response map under key "prescription"
            response.put("prescription", prescriptions);

            // Return 200 OK status along with the retrieved prescription data
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any MongoDB query exceptions
        } catch (Exception e) {

            // Put a clear error message into the response map
            response.put("message", "Error retrieving prescription: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close getPrescription
    }

// Close the PrescriptionService class
}
