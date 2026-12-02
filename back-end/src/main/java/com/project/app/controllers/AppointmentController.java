// This tells Java which folder package this appointment web controller belongs to
package com.project.back_end.controllers;

// This imports our Appointment database entity class
import com.project.back_end.models.Appointment;

// This imports AppointmentService to execute appointment booking, retrieval, update, and cancellation
import com.project.back_end.services.AppointmentService;

// This imports our shared coordinator Service class for JWT token checks and slot validation
import com.project.back_end.services.Service;

// This imports @Valid so Spring automatically checks validation rules on incoming Appointment objects
import jakarta.validation.Valid;

// This imports HttpStatus so we can return clean codes like 201 Created, 400 Bad Request, or 409 Conflict
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so endpoints return both HTTP status codes and JSON messages
import org.springframework.http.ResponseEntity;

// This imports @DeleteMapping to handle HTTP DELETE requests for cancelling appointments
import org.springframework.web.bind.annotation.DeleteMapping;

// This imports @GetMapping to handle HTTP GET requests for fetching appointments
import org.springframework.web.bind.annotation.GetMapping;

// This imports @PathVariable to capture values like date, ID, and token directly from the URL path
import org.springframework.web.bind.annotation.PathVariable;

// This imports @PostMapping to handle HTTP POST requests for booking new appointments
import org.springframework.web.bind.annotation.PostMapping;

// This imports @PutMapping to handle HTTP PUT requests for updating existing appointments
import org.springframework.web.bind.annotation.PutMapping;

// This imports @RequestBody to read JSON appointment data sent inside the request body
import org.springframework.web.bind.annotation.RequestBody;

// This imports @RequestMapping to set the base web URL "/appointments" for this entire controller
import org.springframework.web.bind.annotation.RequestMapping;

// This imports @RestController to designate this class as a JSON REST API controller
import org.springframework.web.bind.annotation.RestController;

// This imports LocalDate so Spring converts date strings (e.g. "2026-12-02") in URLs automatically
import java.time.LocalDate;

// This imports HashMap to construct structured JSON response maps
import java.util.HashMap;

// This imports Map for response return types
import java.util.Map;

// Marks this class as a REST API controller returning JSON responses
@RestController

// Sets the base URL route "/appointments" for all endpoints in this controller
@RequestMapping("/appointments")

// Exposes REST API endpoints for viewing, booking, updating, and cancelling clinic appointments
public class AppointmentController {

    // Stores a reference to AppointmentService for database appointment operations
    private final AppointmentService appointmentService;

    // Stores a reference to our shared Service for security token and slot validation
    private final Service service;

    // Constructor injection: Spring automatically provides both services when starting up
    public AppointmentController(AppointmentService appointmentService, Service service) {

        // Save the injected AppointmentService
        this.appointmentService = appointmentService;

        // Save the injected shared Service
        this.service = service;

    // Close the constructor
    }

    // Listens for HTTP GET requests like /appointments/2026-12-02/John/eyJ...
    @GetMapping("/{date}/{patientName}/{token}")

    // Fetches daily appointments for a logged-in doctor, optionally filtered by patient name
    public ResponseEntity<Map<String, Object>> getAppointments(@PathVariable LocalDate date,
                                                               @PathVariable String patientName,
                                                               @PathVariable String token) {

        // Verify that the provided JWT token belongs to a valid logged-in doctor
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");

        // If the token failed verification (invalid or expired)
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Create a generic Object map to hold the error message safely
            Map<String, Object> errorBody = new HashMap<>(tokenCheck.getBody());

            // Return the unauthorized error status and message
            return ResponseEntity.status(tokenCheck.getStatusCode()).body(errorBody);

        // Close token validation check
        }

        // Token is valid: fetch matching appointments for this doctor on that date and return 200 OK
        return ResponseEntity.status(HttpStatus.OK).body(appointmentService.getAppointment(patientName, date, token));

    // Close getAppointments
    }

    // Listens for HTTP POST requests to /appointments/{token} when a patient books a slot
    @PostMapping("/{token}")

    // Validates patient token and doctor slot availability, then saves the new appointment
    public ResponseEntity<Map<String, String>> bookAppointment(@Valid @RequestBody Appointment appointment,
                                                               @PathVariable String token) {

        // Create an empty map to build our JSON reply message
        Map<String, String> response = new HashMap<>();

        // Verify that the provided JWT token belongs to a valid logged-in patient
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");

        // If the patient token is invalid or expired
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the unauthorized error response immediately
            return tokenCheck;

        // Close token check
        }

        // Ask Service to confirm that the chosen doctor exists and the time slot is open
        int slotStatus = service.validateAppointment(appointment);

        // If slotStatus is -1, no doctor exists with the given ID
        if (slotStatus == -1) {

            // Add error explanation message
            response.put("message", "Invalid doctor ID.");

            // Return 404 Not Found status
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

        // If slotStatus is 0, the requested slot is already booked or outside working hours
        } else if (slotStatus == 0) {

            // Add conflict explanation message
            response.put("message", "Appointment slot is unavailable or already booked.");

            // Return 409 Conflict status
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        // Close slot availability check
        }

        // Attempt to save the validated appointment into MySQL
        int booked = appointmentService.bookAppointment(appointment);

        // If booking succeeded (returned 1)
        if (booked == 1) {

            // Add confirmation message
            response.put("message", "Appointment booked successfully.");

            // Return 201 Created status confirming the booking
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        // Close booking success check
        }

        // Otherwise, an unexpected database error prevented saving
        response.put("message", "Failed to book appointment.");

        // Return 500 Internal Server Error status
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

    // Close bookAppointment
    }

    // Listens for HTTP PUT requests to /appointments/{token} when updating an existing booking
    @PutMapping("/{token}")

    // Validates patient token and delegates updating the appointment to AppointmentService
    public ResponseEntity<Map<String, String>> updateAppointment(@Valid @RequestBody Appointment appointment,
                                                                 @PathVariable String token) {

        // Verify that the token belongs to a valid logged-in patient
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the unauthorized error response
            return tokenCheck;

        // Close token check
        }

        // Token is valid: delegate update and validation logic to AppointmentService
        return appointmentService.updateAppointment(appointment);

    // Close updateAppointment
    }

    // Listens for HTTP DELETE requests to /appointments/{id}/{token} when cancelling a booking
    @DeleteMapping("/{id}/{token}")

    // Validates patient token and cancels the matching appointment
    public ResponseEntity<Map<String, String>> cancelAppointment(@PathVariable long id,
                                                                 @PathVariable String token) {

        // Verify that the token belongs to a valid logged-in patient
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the unauthorized error response
            return tokenCheck;

        // Close token check
        }

        // Token is valid: delegate ownership verification and cancellation to AppointmentService
        return appointmentService.cancelAppointment(id, token);

    // Close cancelAppointment
    }

// Close AppointmentController class
}
