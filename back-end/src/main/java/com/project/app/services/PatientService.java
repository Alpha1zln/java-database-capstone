// This tells Java which folder package this patient service belongs to
package com.project.back_end.services;

// This imports AppointmentDTO, our clean messenger slip for sending appointment details to the frontend
import com.project.back_end.DTO.AppointmentDTO;

// This imports our Appointment database entity class
import com.project.back_end.models.Appointment;

// This imports our Patient database entity class
import com.project.back_end.models.Patient;

// This imports AppointmentRepository so we can search and filter a patient's bookings
import com.project.back_end.repo.AppointmentRepository;

// This imports PatientRepository so we can save new patients and look up existing ones
import com.project.back_end.repo.PatientRepository;

// This imports HttpStatus so we can return clean status codes like 200 OK, 401 Unauthorized, or 500 Error
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so our methods return both HTTP status codes and JSON bodies
import org.springframework.http.ResponseEntity;

// This imports @Service so Spring Boot recognizes and manages this class as a business service
import org.springframework.stereotype.Service;

// This imports @Transactional so database queries safely keep session connections open while reading fields
import org.springframework.transaction.annotation.Transactional;

// This imports HashMap to build structured JSON responses easily
import java.util.HashMap;

// This imports List so we can handle collections of appointments and DTOs
import java.util.List;

// This imports Map for response return types
import java.util.Map;

// This imports Collectors to smoothly convert Appointment entity lists into AppointmentDTO lists
import java.util.stream.Collectors;

// Marks this class as a Spring-managed business service for patient operations
@Service

// Handles creating patient accounts, retrieving patient profiles, and filtering patient appointments
public class PatientService {

    // Stores a reference to the Patient MySQL repository
    private final PatientRepository patientRepository;

    // Stores a reference to the Appointment MySQL repository
    private final AppointmentRepository appointmentRepository;

    // Stores a reference to TokenService so we can read the patient's email from their JWT token
    private final TokenService tokenService;

    // Constructor injection: Spring automatically supplies all required dependencies at startup
    public PatientService(PatientRepository patientRepository,
                          AppointmentRepository appointmentRepository,
                          TokenService tokenService) {

        // Save the injected Patient repository
        this.patientRepository = patientRepository;

        // Save the injected Appointment repository
        this.appointmentRepository = appointmentRepository;

        // Save the injected TokenService
        this.tokenService = tokenService;

    // Close the constructor
    }

    // Helper method that converts an internal Appointment database entity into a safe AppointmentDTO slip
    private AppointmentDTO convertToDTO(Appointment appointment) {

        // Build and return an AppointmentDTO containing flat, safe doctor, patient, and schedule fields
        return new AppointmentDTO(

                // Copy the appointment's unique ID
                appointment.getId(),

                // Copy the assigned doctor's ID
                appointment.getDoctor().getId(),

                // Copy the assigned doctor's full name
                appointment.getDoctor().getName(),

                // Copy the patient's ID
                appointment.getPatient().getId(),

                // Copy the patient's full name
                appointment.getPatient().getName(),

                // Copy the patient's email address
                appointment.getPatient().getEmail(),

                // Copy the patient's phone number
                appointment.getPatient().getPhone(),

                // Copy the patient's residential address
                appointment.getPatient().getAddress(),

                // Copy the full appointment start date and time
                appointment.getAppointmentTime(),

                // Copy the numeric status code (0 = Scheduled, 1 = Completed)
                appointment.getStatus()

        // Close AppointmentDTO constructor call
        );

    // Close convertToDTO
    }

    // Saves a brand new patient to MySQL; returns 1 on success or 0 if an error happens
    public int createPatient(Patient patient) {

        // Wrap in try-catch so database failures return 0 instead of crashing
        try {

            // Save the patient entity into the MySQL patient table
            patientRepository.save(patient);

            // Return 1 meaning patient creation succeeded
            return 1;

        // Catch any database constraint or connection errors
        } catch (Exception e) {

            // Return 0 meaning saving the patient failed
            return 0;

        // Close try-catch block
        }

    // Close createPatient
    }

    // Keeps the transaction open while reading doctor and patient relationships from appointments
    @Transactional(readOnly = true)

    // Retrieves all appointments belonging to a specific patient after verifying their JWT token identity
    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long id, String token) {

        // Create an empty map to build our JSON response
        Map<String, Object> response = new HashMap<>();

        // Wrap in try-catch to safely catch token or database errors
        try {

            // Extract the logged-in patient's email address from their JWT token
            String email = tokenService.extractEmail(token);

            // Look up the patient record matching that email address
            Patient patient = patientRepository.findByEmail(email);

            // Verify that the patient exists AND their ID matches the requested ID (prevents snooping on others)
            if (patient == null || !patient.getId().equals(id)) {

                // Add an unauthorized warning message
                response.put("message", "Unauthorized access to patient appointments.");

                // Return 401 Unauthorized status
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            // Close authorization check
            }

            // Query all appointments belonging to this patient ID
            List<Appointment> appointments = appointmentRepository.findByPatientId(id);

            // Convert every raw Appointment entity into a safe AppointmentDTO slip
            List<AppointmentDTO> dtos = appointments.stream()

                    // Map each appointment entity using our convertToDTO helper
                    .map(this::convertToDTO)

                    // Collect all converted slips into a list
                    .collect(Collectors.toList());

            // Put the DTO list into the response map under key "appointments"
            response.put("appointments", dtos);

            // Return 200 OK status with the patient's appointments
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected errors
        } catch (Exception e) {

            // Add an error explanation message
            response.put("message", "Error fetching appointments: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close getPatientAppointment
    }

    // Keeps transaction open to safely read related entities before mapping to DTOs
    @Transactional(readOnly = true)

    // Filters a patient's appointments by condition ("past" -> status 1, "future" -> status 0)
    public ResponseEntity<Map<String, Object>> filterByCondition(String condition, Long id) {

        // Create an empty map for the response
        Map<String, Object> response = new HashMap<>();

        // Wrap filtering logic in try-catch
        try {

            // Declare status integer variable to hold 0 (future) or 1 (past)
            int status;

            // Check if the user asked for past completed appointments
            if ("past".equalsIgnoreCase(condition)) {

                // Status 1 represents completed/past appointments
                status = 1;

            // Check if the user asked for upcoming future scheduled appointments
            } else if ("future".equalsIgnoreCase(condition)) {

                // Status 0 represents upcoming/scheduled appointments
                status = 0;

            // Handle any unrecognized filter keyword
            } else {

                // Add an error message for invalid condition text
                response.put("message", "Invalid condition. Use 'past' or 'future'.");

                // Return 400 Bad Request status
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

            // Close condition check
            }

            // Fetch appointments matching patient ID and status, sorted from earliest to latest
            List<Appointment> appointments = appointmentRepository.findByPatient_IdAndStatusOrderByAppointmentTimeAsc(id, status);

            // Convert raw entities into clean AppointmentDTO objects
            List<AppointmentDTO> dtos = appointments.stream()

                    // Transform each appointment to AppointmentDTO
                    .map(this::convertToDTO)

                    // Gather into a List
                    .collect(Collectors.toList());

            // Add the filtered appointments to the response body
            response.put("appointments", dtos);

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected exceptions
        } catch (Exception e) {

            // Add error details to response
            response.put("message", "Error filtering appointments by condition: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close filterByCondition
    }

    // Keeps transaction open to safely map nested doctor and patient fields
    @Transactional(readOnly = true)

    // Filters a specific patient's appointments by matching a partial doctor name
    public ResponseEntity<Map<String, Object>> filterByDoctor(String name, Long patientId) {

        // Create an empty map for the JSON reply
        Map<String, Object> response = new HashMap<>();

        // Wrap query and conversion in try-catch
        try {

            // Call our repository JPQL query matching doctor name and patient ID
            List<Appointment> appointments = appointmentRepository.filterByDoctorNameAndPatientId(name, patientId);

            // Convert each appointment entity into an AppointmentDTO
            List<AppointmentDTO> dtos = appointments.stream()

                    // Map each Appointment using convertToDTO
                    .map(this::convertToDTO)

                    // Collect into a List
                    .collect(Collectors.toList());

            // Place the filtered list into the response map
            response.put("appointments", dtos);

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected database errors
        } catch (Exception e) {

            // Add error explanation to response
            response.put("message", "Error filtering appointments by doctor: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close filterByDoctor
    }

    // Keeps transaction open to read relationships safely
    @Transactional(readOnly = true)

    // Filters a patient's appointments by BOTH doctor name AND time condition ("past" or "future")
    public ResponseEntity<Map<String, Object>> filterByDoctorAndCondition(String condition, String name, long patientId) {

        // Create an empty map for the JSON reply
        Map<String, Object> response = new HashMap<>();

        // Wrap filtering logic in try-catch
        try {

            // Variable to store status integer (0 for future, 1 for past)
            int status;

            // Check if condition requests past appointments
            if ("past".equalsIgnoreCase(condition)) {

                // Completed status = 1
                status = 1;

            // Check if condition requests future appointments
            } else if ("future".equalsIgnoreCase(condition)) {

                // Scheduled status = 0
                status = 0;

            // Handle invalid condition text
            } else {

                // Explain valid condition keywords
                response.put("message", "Invalid condition. Use 'past' or 'future'.");

                // Return 400 Bad Request status
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

            // Close condition check
            }

            // Call repository JPQL query filtering by doctor name, patient ID, and status
            List<Appointment> appointments = appointmentRepository.filterByDoctorNameAndPatientIdAndStatus(name, patientId, status);

            // Convert matching entities into AppointmentDTO objects
            List<AppointmentDTO> dtos = appointments.stream()

                    // Convert each item via convertToDTO
                    .map(this::convertToDTO)

                    // Collect into List
                    .collect(Collectors.toList());

            // Attach the filtered appointment list to the response
            response.put("appointments", dtos);

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected database errors
        } catch (Exception e) {

            // Attach error description to response
            response.put("message", "Error filtering appointments: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close filterByDoctorAndCondition
    }

    // Fetches a logged-in patient's full profile details using their JWT token
    public ResponseEntity<Map<String, Object>> getPatientDetails(String token) {

        // Create an empty map for the JSON reply
        Map<String, Object> response = new HashMap<>();

        // Wrap lookup in try-catch to protect against expired tokens or DB issues
        try {

            // Extract the patient's email from inside the JWT token
            String email = tokenService.extractEmail(token);

            // Look up the patient entity in MySQL using that email
            Patient patient = patientRepository.findByEmail(email);

            // If no matching patient is found in the database
            if (patient == null) {

                // Add a not-found error message
                response.put("message", "Patient not found.");

                // Return 404 Not Found status
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

            // Close null check
            }

            // Put the found Patient object into the response map under key "patient"
            response.put("patient", patient);

            // Return 200 OK status with the patient's profile
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any token parsing or database errors
        } catch (Exception e) {

            // Attach error description to response
            response.put("message", "Error retrieving patient details: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close getPatientDetails
    }

// Close the PatientService class
}
