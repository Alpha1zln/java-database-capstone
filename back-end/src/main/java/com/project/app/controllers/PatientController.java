// This tells Java which folder package this patient web controller belongs to
package com.project.back_end.controllers;

// This imports Login DTO carrying the patient's email (identifier) and password
import com.project.back_end.DTO.Login;

// This imports Patient database entity class
import com.project.back_end.models.Patient;

// This imports PatientService for creating patients, reading details, and filtering appointments
import com.project.back_end.services.PatientService;

// This imports our shared coordinator Service class for token validation and patient checks
import com.project.back_end.services.Service;

// This imports @Valid so Spring automatically checks validation rules on incoming Patient signup payloads
import jakarta.validation.Valid;

// This imports HttpStatus to return clean HTTP codes like 201 Created, 409 Conflict, or 500 Error
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so endpoints return both HTTP status codes and JSON payloads
import org.springframework.http.ResponseEntity;

// This imports @GetMapping to handle HTTP GET requests for reading profile and appointment data
import org.springframework.web.bind.annotation.GetMapping;

// This imports @PathVariable to capture values like patient ID, condition, and token from URLs
import org.springframework.web.bind.annotation.PathVariable;

// This imports @PostMapping to handle HTTP POST requests for patient registration and login
import org.springframework.web.bind.annotation.PostMapping;

// This imports @RequestBody to read JSON patient details sent inside the request body
import org.springframework.web.bind.annotation.RequestBody;

// This imports @RequestMapping to set the base web URL "/patient" for all routes here
import org.springframework.web.bind.annotation.RequestMapping;

// This imports @RestController to mark this class as a JSON REST API controller
import org.springframework.web.bind.annotation.RestController;

// This imports HashMap to build structured JSON reply maps
import java.util.HashMap;

// This imports Map for response return types
import java.util.Map;

// Marks this class as a REST API controller returning JSON responses
@RestController

// Sets the base URL route "/patient" for all patient endpoints
@RequestMapping("/patient")

// Exposes REST API endpoints for patient signup, login, profile lookup, and appointment tracking
public class PatientController {

    // Stores a reference to PatientService for patient business operations
    private final PatientService patientService;

    // Stores a reference to shared Service for token validation and login checking
    private final Service service;

    // Constructor injection: Spring automatically supplies both services when starting up
    public PatientController(PatientService patientService, Service service) {

        // Save the injected PatientService
        this.patientService = patientService;

        // Save the injected shared Service
        this.service = service;

    // Close the constructor
    }

    // 1. Endpoint to retrieve the logged-in patient's profile details from their JWT token
    @GetMapping("/{token}")

    // Validates the patient's JWT token and returns their profile info
    public ResponseEntity<Map<String, Object>> getPatient(@PathVariable String token) {

        // Verify that the provided token is valid for the "patient" role
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the unauthorized error status and message safely wrapped in an Object map
            return ResponseEntity.status(tokenCheck.getStatusCode()).body(new HashMap<>(tokenCheck.getBody()));

        // Close token check
        }

        // Token is valid: fetch and return the patient's profile from PatientService
        return patientService.getPatientDetails(token);

    // Close getPatient
    }

    // 2. Endpoint allowing a new patient to create an account (Signup)
    @PostMapping

    // Validates unique email/phone and saves a new patient into MySQL
    public ResponseEntity<Map<String, String>> createPatient(@Valid @RequestBody Patient patient) {

        // Create an empty map for our status reply
        Map<String, String> response = new HashMap<>();

        // Ask Service to confirm that neither email nor phone number is already registered
        boolean isUnique = service.validatePatient(patient);

        // If a patient with this email or phone already exists
        if (!isUnique) {

            // Put duplicate conflict warning message
            response.put("message", "Patient with email id or phone no already exist");

            // Return 409 Conflict status
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        // Close duplicate check
        }

        // Attempt to save the new patient via PatientService (1=created, 0=error)
        int created = patientService.createPatient(patient);

        // If saved successfully
        if (created == 1) {

            // Put signup success confirmation text
            response.put("message", "Signup successful");

            // Return 201 Created status
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        // Close success check
        }

        // Otherwise, an internal database failure occurred
        response.put("message", "Internal server error");

        // Return 500 Internal Server Error status
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

    // Close createPatient
    }

    // 3. Endpoint handling Patient login authentication requests
    @PostMapping("/login")

    // Checks the patient's email (identifier) and password and issues a JWT token if valid
    public ResponseEntity<Map<String, String>> login(@RequestBody Login login) {

        // Delegate patient login validation to shared Service
        return service.validatePatientLogin(login);

    // Close login
    }

    // 4. Endpoint retrieving all appointments booked by a specific patient ID
    @GetMapping("/{id}/{token}")

    // Validates the patient's JWT token and fetches their appointments list
    public ResponseEntity<Map<String, Object>> getPatientAppointment(@PathVariable Long id,
                                                                     @PathVariable String token) {

        // Verify that the provided token is valid for the "patient" role
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return unauthorized error status and message
            return ResponseEntity.status(tokenCheck.getStatusCode()).body(new HashMap<>(tokenCheck.getBody()));

        // Close token check
        }

        // Token is valid: fetch appointments for this patient ID from PatientService
        return patientService.getPatientAppointment(id, token);

    // Close getPatientAppointment
    }

    // 5. Endpoint filtering the logged-in patient's appointments by condition ("past"/"future") and doctor name
    @GetMapping("/filter/{condition}/{name}/{token}")

    // Validates the patient's token and delegates filtering to shared Service
    public ResponseEntity<Map<String, Object>> filterPatientAppointment(@PathVariable String condition,
                                                                        @PathVariable String name,
                                                                        @PathVariable String token) {

        // Verify that the provided token is valid for the "patient" role
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return unauthorized error status and message
            return ResponseEntity.status(tokenCheck.getStatusCode()).body(new HashMap<>(tokenCheck.getBody()));

        // Close token check
        }

        // Token is valid: ask shared Service to filter appointments matching condition and doctor name
        return service.filterPatient(condition, name, token);

    // Close filterPatientAppointment
    }

// Close PatientController class
}
