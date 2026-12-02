// This tells Java which folder package this central coordinator service belongs to
package com.project.back_end.services;

// This imports Login DTO containing login identifier (email/username) and password
import com.project.back_end.DTO.Login;

// This imports Admin entity model for verifying administrator login accounts
import com.project.back_end.models.Admin;

// This imports Appointment entity model for checking doctor time slot availability
import com.project.back_end.models.Appointment;

// This imports Doctor entity model for verifying doctor existence
import com.project.back_end.models.Doctor;

// This imports Patient entity model for registration uniqueness and login validation
import com.project.back_end.models.Patient;

// This imports AdminRepository to search Admin accounts by username
import com.project.back_end.repo.AdminRepository;

// This imports DoctorRepository to check if a doctor exists by ID
import com.project.back_end.repo.DoctorRepository;

// This imports PatientRepository to search Patient accounts by email or phone
import com.project.back_end.repo.PatientRepository;

// This imports HttpStatus so we can return clean status codes like 200 OK or 401 Unauthorized
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so our service returns both HTTP status codes and JSON bodies
import org.springframework.http.ResponseEntity;

// This imports LocalDate to pass appointment date when checking doctor schedule slots
import java.time.LocalDate;

// This imports DateTimeFormatter to format time slots like "09:00" for comparison
import java.time.format.DateTimeFormatter;

// This imports HashMap to build structured JSON maps easily
import java.util.HashMap;

// This imports List for holding available doctor time slots
import java.util.List;

// This imports Map for response return types
import java.util.Map;

// This imports Optional to safely verify if a doctor ID exists in MySQL
import java.util.Optional;

// Full annotation path avoids name conflict because this class itself is also named Service
@org.springframework.stereotype.Service

// Central shared service handling authentication, token verification, slot validation, and search routing
public class Service {

    // Stores TokenService to generate and verify JWT tokens
    private final TokenService tokenService;

    // Stores AdminRepository to look up Admin accounts
    private final AdminRepository adminRepository;

    // Stores DoctorRepository to look up Doctor accounts
    private final DoctorRepository doctorRepository;

    // Stores PatientRepository to look up Patient accounts
    private final PatientRepository patientRepository;

    // Stores DoctorService to delegate doctor search and availability checks
    private final DoctorService doctorService;

    // Stores PatientService to delegate patient appointment filtering
    private final PatientService patientService;

    // Constructor injection: Spring automatically provides all 6 dependencies when creating Service
    public Service(TokenService tokenService,
                   AdminRepository adminRepository,
                   DoctorRepository doctorRepository,
                   PatientRepository patientRepository,
                   DoctorService doctorService,
                   PatientService patientService) {

        // Save the injected TokenService
        this.tokenService = tokenService;

        // Save the injected AdminRepository
        this.adminRepository = adminRepository;

        // Save the injected DoctorRepository
        this.doctorRepository = doctorRepository;

        // Save the injected PatientRepository
        this.patientRepository = patientRepository;

        // Save the injected DoctorService
        this.doctorService = doctorService;

        // Save the injected PatientService
        this.patientService = patientService;

    // Close the constructor
    }

    // Helper method that checks if a filter string from URL is blank or literal "null"
    private boolean hasValue(String val) {

        // Return true only if text is non-null, not empty, and not the string "null"
        return val != null && !val.trim().isEmpty() && !"null".equalsIgnoreCase(val.trim());

    // Close hasValue
    }

    // Verifies if a JWT token is valid and belongs to the expected user role (admin, doctor, patient)
    public ResponseEntity<Map<String, String>> validateToken(String token, String user) {

        // Create an empty map for our JSON reply
        Map<String, String> response = new HashMap<>();

        // Ask TokenService whether the token is genuine, unexpired, and matches the given role
        boolean isValid = tokenService.validateToken(token, user);

        // If the token failed verification
        if (!isValid) {

            // Add an informative error message
            response.put("message", "Invalid or expired token.");

            // Return 401 Unauthorized status
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

        // Close invalid check
        }

        // Token passed verification; return 200 OK with an empty map (empty map means valid token)
        return ResponseEntity.status(HttpStatus.OK).body(response);

    // Close validateToken
    }

    // Validates an Administrator's username and password, issuing a JWT token if correct
    public ResponseEntity<Map<String, String>> validateAdmin(Admin receivedAdmin) {

        // Create an empty map for the JSON reply
        Map<String, String> response = new HashMap<>();

        // Wrap database check and token generation in try-catch
        try {

            // Look up the Admin account in MySQL by username
            Admin admin = adminRepository.findByUsername(receivedAdmin.getUsername());

            // Check if no Admin was found OR if the password does not match
            if (admin == null || !admin.getPassword().equals(receivedAdmin.getPassword())) {

                // Add invalid credentials message
                response.put("message", "Invalid username or password.");

                // Return 401 Unauthorized status
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            // Close credential check
            }

            // Generate a signed 7-day JWT token carrying the admin's username
            String token = tokenService.generateToken(admin.getUsername());

            // Put the token inside the response body
            response.put("token", token);

            // Return 200 OK status with the JWT token
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected database or server errors
        } catch (Exception e) {

            // Add error explanation message
            response.put("message", "Internal server error during admin login.");

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close validateAdmin
    }

    // Smart router method that delegates doctor filtering based on whichever criteria (name, specialty, time) are given
    public Map<String, Object> filterDoctor(String name, String specialty, String time) {

        // Check whether each optional search criterion actually contains a filter value
        boolean hasName = hasValue(name);
        boolean hasSpecialty = hasValue(specialty);
        boolean hasTime = hasValue(time);

        // Case 1: All three filters (name, specialty, time) were provided
        if (hasName && hasSpecialty && hasTime) {

            // Call triple-filter method in DoctorService
            return doctorService.filterDoctorsByNameSpecilityandTime(name, specialty, time);

        // Case 2: Both name and specialty were provided
        } else if (hasName && hasSpecialty) {

            // Call name + specialty filter method
            return doctorService.filterDoctorByNameAndSpecility(name, specialty);

        // Case 3: Both name and shift time were provided
        } else if (hasName && hasTime) {

            // Call name + time filter method
            return doctorService.filterDoctorByNameAndTime(name, time);

        // Case 4: Both specialty and shift time were provided
        } else if (hasSpecialty && hasTime) {

            // Call specialty + time filter method
            return doctorService.filterDoctorByTimeAndSpecility(specialty, time);

        // Case 5: Only doctor name was provided
        } else if (hasName) {

            // Call partial name search method
            return doctorService.findDoctorByName(name);

        // Case 6: Only specialty was provided
        } else if (hasSpecialty) {

            // Call specialty filter method
            return doctorService.filterDoctorBySpecility(specialty);

        // Case 7: Only shift time (AM/PM) was provided
        } else if (hasTime) {

            // Call time filter method
            return doctorService.filterDoctorsByTime(time);

        // Case 8: No filters were provided at all; return all doctors in the clinic
        } else {

            // Create a map to wrap the full list of doctors under key "doctors"
            Map<String, Object> result = new HashMap<>();

            // Fetch every registered doctor
            result.put("doctors", doctorService.getDoctors());

            // Return the map
            return result;

        // Close condition checks
        }

    // Close filterDoctor
    }

    // Checks if a requested appointment slot is valid: returns 1 if available, 0 if taken/unavailable, -1 if doctor missing
    public int validateAppointment(Appointment appointment) {

        // Ensure the appointment actually specifies a doctor with an ID
        if (appointment == null || appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {

            // Return -1 meaning no valid doctor was specified
            return -1;

        // Close null check
        }

        // Extract the requested doctor's ID
        Long doctorId = appointment.getDoctor().getId();

        // Check MySQL to confirm that this doctor exists
        Optional<Doctor> optionalDoctor = doctorRepository.findById(doctorId);

        // If no doctor exists with that ID
        if (optionalDoctor.isEmpty()) {

            // Return -1 meaning doctor not found
            return -1;

        // Close existence check
        }

        // Extract the calendar date of the requested appointment
        LocalDate appointmentDate = appointment.getAppointmentTime().toLocalDate();

        // Fetch all currently open, unbooked slots for this doctor on that date
        List<String> availableSlots = doctorService.getDoctorAvailability(doctorId, appointmentDate);

        // Format the requested appointment start time as "HH:mm" (e.g. "09:00")
        String requestedStartTime = appointment.getAppointmentTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));

        // Check whether any open slot starts at the exact requested time
        boolean slotAvailable = availableSlots.stream()

                // Compare slot start part before "-" against requestedStartTime
                .anyMatch(slot -> slot.split("-")[0].trim().equals(requestedStartTime));

        // Return 1 if open slot matches, or 0 if slot is already booked or outside working hours
        return slotAvailable ? 1 : 0;

    // Close validateAppointment
    }

    // Checks whether a new patient can register: returns true if email AND phone are both unused, false if duplicate
    public boolean validatePatient(Patient patient) {

        // Look up in MySQL whether any patient already uses this email or phone number
        Patient existing = patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone());

        // Return true only if NO matching patient was found
        return existing == null;

    // Close validatePatient
    }

    // Validates a patient's email and password and issues a JWT token if valid
    public ResponseEntity<Map<String, String>> validatePatientLogin(Login login) {

        // Create an empty map for the JSON reply
        Map<String, String> response = new HashMap<>();

        // Wrap lookup and token generation in try-catch
        try {

            // Find the patient in MySQL using their email (sent as login identifier)
            Patient patient = patientRepository.findByEmail(login.getIdentifier());

            // Check if patient does not exist OR password does not match
            if (patient == null || !patient.getPassword().equals(login.getPassword())) {

                // Add error explanation message
                response.put("message", "Invalid email or password.");

                // Return 401 Unauthorized status
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            // Close credential check
            }

            // Generate a signed 7-day JWT token carrying the patient's email
            String token = tokenService.generateToken(patient.getEmail());

            // Put the token inside the JSON response body
            response.put("token", token);

            // Return 200 OK status with the token
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected database or server errors
        } catch (Exception e) {

            // Add error explanation message
            response.put("message", "Internal server error during patient login.");

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close validatePatientLogin
    }

    // Filters the logged-in patient's appointment history by optional condition ("past"/"future") and doctor name
    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {

        // Create an empty map for error responses if needed
        Map<String, Object> response = new HashMap<>();

        // Wrap token extraction and routing in try-catch
        try {

            // Extract the logged-in patient's email address from the JWT token
            String email = tokenService.extractEmail(token);

            // Find the matching Patient record in MySQL
            Patient patient = patientRepository.findByEmail(email);

            // If no matching patient exists
            if (patient == null) {

                // Add unauthorized error message
                response.put("message", "Patient not found for provided token.");

                // Return 401 Unauthorized status
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            // Close null check
            }

            // Check whether condition and doctor name actually contain search values
            boolean hasCondition = hasValue(condition);
            boolean hasName = hasValue(name);

            // Case 1: Both condition ("past"/"future") and doctor name were given
            if (hasCondition && hasName) {

                // Delegate to combined filter in PatientService
                return patientService.filterByDoctorAndCondition(condition, name, patient.getId());

            // Case 2: Only condition ("past"/"future") was given
            } else if (hasCondition) {

                // Delegate to condition filter in PatientService
                return patientService.filterByCondition(condition, patient.getId());

            // Case 3: Only doctor name was given
            } else if (hasName) {

                // Delegate to doctor name filter in PatientService
                return patientService.filterByDoctor(name, patient.getId());

            // Case 4: No filters given; return all appointments for this patient
            } else {

                // Delegate to full appointment list lookup in PatientService
                return patientService.getPatientAppointment(patient.getId(), token);

            // Close filter routing conditions
            }

        // Catch any token parsing or database errors
        } catch (Exception e) {

            // Add error explanation to response
            response.put("message", "Error filtering patient appointments: " + e.getMessage());

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close filterPatient
    }

// Close the Service class
}
