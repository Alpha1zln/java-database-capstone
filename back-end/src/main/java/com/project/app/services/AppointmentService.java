// This tells Java which folder package this appointment service belongs to
package com.project.back_end.services;

// This imports AppointmentDTO, our clean messenger slip for sending appointment details to the frontend
import com.project.back_end.DTO.AppointmentDTO;

// This imports our Appointment database entity class
import com.project.back_end.models.Appointment;

// This imports our Doctor database entity class
import com.project.back_end.models.Doctor;

// This imports our Patient database entity class
import com.project.back_end.models.Patient;

// This imports AppointmentRepository to save, delete, update, and search appointments in MySQL
import com.project.back_end.repo.AppointmentRepository;

// This imports DoctorRepository to look up doctors by email or ID
import com.project.back_end.repo.DoctorRepository;

// This imports PatientRepository to look up patients by email or ID
import com.project.back_end.repo.PatientRepository;

// This imports HttpStatus to return clean HTTP codes like 200 OK, 400 Bad Request, or 404 Not Found
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so our update and cancel methods return HTTP status codes and JSON messages
import org.springframework.http.ResponseEntity;

// This imports @Transactional to ensure appointment writes, updates, and reads execute safely inside transactions
import org.springframework.transaction.annotation.Transactional;

// This imports LocalDate so doctors can pull all appointments for a selected calendar day
import java.time.LocalDate;

// This imports LocalDateTime to define start and end boundaries for a calendar day
import java.time.LocalDateTime;

// This imports LocalTime to calculate 00:00 and 23:59:59 timestamps
import java.time.LocalTime;

// This imports HashMap to construct clean JSON response maps
import java.util.HashMap;

// This imports List for collections of appointments and DTOs
import java.util.List;

// This imports Map for response return types
import java.util.Map;

// This imports Optional to safely check if an appointment exists by ID
import java.util.Optional;

// This imports Collectors to convert Appointment entity lists into AppointmentDTO lists
import java.util.stream.Collectors;

// Marks this class as a Spring-managed service component using full path to avoid conflict with our Service class
@org.springframework.stereotype.Service

// Handles booking, updating, canceling, status changes, and doctor-side retrieval of appointments
public class AppointmentService {

    // Stores a reference to the Appointment MySQL repository
    private final AppointmentRepository appointmentRepository;

    // Stores a reference to the Patient MySQL repository
    private final PatientRepository patientRepository;

    // Stores a reference to the Doctor MySQL repository
    private final DoctorRepository doctorRepository;

    // Stores a reference to TokenService so we can read email identities from JWT tokens
    private final TokenService tokenService;

    // Stores a reference to our shared Service class to validate open doctor time slots
    private final Service service;

    // Constructor injection: Spring supplies all required repositories and helper services at startup
    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository,
                              TokenService tokenService,
                              Service service) {

        // Save the injected Appointment repository
        this.appointmentRepository = appointmentRepository;

        // Save the injected Patient repository
        this.patientRepository = patientRepository;

        // Save the injected Doctor repository
        this.doctorRepository = doctorRepository;

        // Save the injected TokenService
        this.tokenService = tokenService;

        // Save the injected shared Service
        this.service = service;

    // Close the constructor
    }

    // Helper method converting an Appointment entity into a clean AppointmentDTO slip for frontend display
    private AppointmentDTO convertToDTO(Appointment appointment) {

        // Build and return the flat DTO containing doctor, patient, and schedule fields
        return new AppointmentDTO(

                // Copy appointment ID
                appointment.getId(),

                // Copy doctor ID
                appointment.getDoctor().getId(),

                // Copy doctor name
                appointment.getDoctor().getName(),

                // Copy patient ID
                appointment.getPatient().getId(),

                // Copy patient name
                appointment.getPatient().getName(),

                // Copy patient email
                appointment.getPatient().getEmail(),

                // Copy patient phone
                appointment.getPatient().getPhone(),

                // Copy patient home address
                appointment.getPatient().getAddress(),

                // Copy scheduled start timestamp
                appointment.getAppointmentTime(),

                // Copy status integer
                appointment.getStatus()

        // Close constructor call
        );

    // Close convertToDTO
    }

    // Wraps booking inside a database transaction so saving stays atomic
    @Transactional

    // Saves a brand new appointment into MySQL; returns 1 on success or 0 if an error occurs
    public int bookAppointment(Appointment appointment) {

        // Wrap database save in try-catch
        try {

            // Persist the new appointment booking to MySQL
            appointmentRepository.save(appointment);

            // Return 1 meaning booking succeeded
            return 1;

        // Catch any database or validation exception
        } catch (Exception e) {

            // Return 0 meaning booking failed
            return 0;

        // Close try-catch block
        }

    // Close bookAppointment
    }

    // Wraps update inside a database transaction
    @Transactional

    // Updates an existing appointment after verifying ownership and confirming doctor slot availability
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {

        // Create an empty map for our JSON reply message
        Map<String, String> response = new HashMap<>();

        // Wrap validation and save in try-catch
        try {

            // Look up the existing appointment record in MySQL by ID
            Optional<Appointment> existingOpt = appointmentRepository.findById(appointment.getId());

            // If no appointment exists with this ID
            if (existingOpt.isEmpty()) {

                // Add not-found message
                response.put("message", "Appointment not found.");

                // Return 404 Not Found status
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

            // Close existence check
            }

            // Retrieve the stored appointment object
            Appointment existing = existingOpt.get();

            // Verify that the patient updating the appointment matches the patient who originally booked it
            if (appointment.getPatient() == null || !existing.getPatient().getId().equals(appointment.getPatient().getId())) {

                // Add ownership mismatch error message
                response.put("message", "Unauthorized: Patient ID does not match existing appointment.");

                // Return 403 Forbidden or 400 Bad Request
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);

            // Close patient ownership check
            }

            // Ask our shared Service to verify that the doctor exists and the new time slot is free
            int validationResult = service.validateAppointment(appointment);

            // If validationResult is -1, the requested doctor does not exist
            if (validationResult == -1) {

                // Add invalid doctor message
                response.put("message", "Invalid doctor ID.");

                // Return 400 Bad Request status
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

            // If validationResult is 0, the requested slot is already booked or outside working hours
            } else if (validationResult == 0) {

                // Add slot unavailable message
                response.put("message", "Selected appointment time slot is already booked or unavailable.");

                // Return 409 Conflict status
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

            // Close validation checks
            }

            // Save the validated updated appointment into MySQL
            appointmentRepository.save(appointment);

            // Add confirmation message
            response.put("message", "Appointment updated successfully.");

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected database errors
        } catch (Exception e) {

            // Add error explanation message
            response.put("message", "Error updating appointment: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close updateAppointment
    }

    // Wraps cancellation inside a database transaction
    @Transactional

    // Cancels (deletes) an appointment after verifying the requesting patient owns it
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {

        // Create an empty map for our JSON reply
        Map<String, String> response = new HashMap<>();

        // Wrap lookup and deletion in try-catch
        try {

            // Find the appointment to cancel by ID
            Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);

            // If no appointment exists with that ID
            if (appointmentOpt.isEmpty()) {

                // Add not-found message
                response.put("message", "Appointment not found.");

                // Return 404 Not Found status
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

            // Close existence check
            }

            // Extract the requesting patient's email from their JWT token
            String email = tokenService.extractEmail(token);

            // Look up the Patient entity matching that email
            Patient patient = patientRepository.findByEmail(email);

            // Get the stored Appointment entity
            Appointment appointment = appointmentOpt.get();

            // Verify that the patient trying to cancel actually owns this appointment
            if (patient == null || !appointment.getPatient().getId().equals(patient.getId())) {

                // Add unauthorized error message
                response.put("message", "Unauthorized: You can only cancel your own appointments.");

                // Return 401 Unauthorized status
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            // Close ownership check
            }

            // Permanently delete the appointment from MySQL
            appointmentRepository.delete(appointment);

            // Add confirmation message
            response.put("message", "Appointment cancelled successfully.");

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected token or database errors
        } catch (Exception e) {

            // Add error explanation message
            response.put("message", "Error cancelling appointment: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close cancelAppointment
    }

    // Keeps transaction open to safely read doctor and patient details before mapping to DTOs
    @Transactional(readOnly = true)

    // Retrieves appointments for the logged-in doctor on a specific date, optionally filtered by patient name
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {

        // Create an empty map for our JSON response
        Map<String, Object> result = new HashMap<>();

        // Extract the logged-in doctor's email address from their JWT token
        String email = tokenService.extractEmail(token);

        // Look up the Doctor entity matching that email
        Doctor doctor = doctorRepository.findByEmail(email);

        // If no doctor matches that token, return an empty appointments list safely
        if (doctor == null) {

            // Put empty list under key "appointments"
            result.put("appointments", List.of());

            // Return result map
            return result;

        // Close null check
        }

        // Calculate the very start of the chosen calendar date (00:00:00)
        LocalDateTime start = date.atStartOfDay();

        // Calculate the very end of the chosen calendar date (23:59:59.999...)
        LocalDateTime end = date.atTime(LocalTime.MAX);

        // Declare list to hold fetched appointments
        List<Appointment> appointments;

        // Check if a patient name search word was provided (ignoring blank or literal "null")
        if (pname != null && !pname.trim().isEmpty() && !"null".equalsIgnoreCase(pname.trim())) {

            // Query appointments matching doctor ID, partial patient name, and selected date range
            appointments = appointmentRepository.findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(

                    // Pass doctor ID
                    doctor.getId(),

                    // Pass trimmed patient name search term
                    pname.trim(),

                    // Pass start of day
                    start,

                    // Pass end of day
                    end

            // Close repository call
            );

        // If no patient name filter was given, fetch all appointments for this doctor on that date
        } else {

            // Query all appointments for this doctor within the day's time window
            appointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(

                    // Pass doctor ID
                    doctor.getId(),

                    // Pass start of day
                    start,

                    // Pass end of day
                    end

            // Close repository call
            );

        // Close search term check
        }

        // Convert every Appointment entity into a safe AppointmentDTO slip
        List<AppointmentDTO> dtos = appointments.stream()

                // Transform each entity via convertToDTO
                .map(this::convertToDTO)

                // Gather into a List
                .collect(Collectors.toList());

        // Store the DTO list inside the result map under key "appointments"
        result.put("appointments", dtos);

        // Return the populated map
        return result;

    // Close getAppointment
    }

    // Wraps status update inside an atomic database transaction
    @Transactional

    // Changes the status code (e.g. 0 = Scheduled -> 1 = Completed) of an appointment
    public void changeStatus(int status, long id) {

        // Delegate status update directly to our custom modifying query in AppointmentRepository
        appointmentRepository.updateStatus(status, id);

    // Close changeStatus
    }

// Close the AppointmentService class
}
