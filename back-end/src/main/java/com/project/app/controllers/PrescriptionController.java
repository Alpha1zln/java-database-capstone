// This tells Java which folder package this prescription web controller belongs to
package com.project.back_end.controllers;

// This imports our Prescription MongoDB document model class
import com.project.back_end.models.Prescription;

// This imports AppointmentService so we can mark an appointment Completed (status = 1) once prescribed
import com.project.back_end.services.AppointmentService;

// This imports PrescriptionService to save and fetch prescription documents in MongoDB
import com.project.back_end.services.PrescriptionService;

// This imports our shared coordinator Service class for doctor JWT token verification
import com.project.back_end.services.Service;

// This imports @Valid so Spring checks validation annotations (medication, dosage, patientName) automatically
import jakarta.validation.Valid;

// This imports ResponseEntity so endpoints return both HTTP status codes and JSON messages
import org.springframework.http.ResponseEntity;

// This imports @GetMapping to handle HTTP GET requests when retrieving prescriptions
import org.springframework.web.bind.annotation.GetMapping;

// This imports @PathVariable to capture appointmentId and token directly from URL paths
import org.springframework.web.bind.annotation.PathVariable;

// This imports @PostMapping to handle HTTP POST requests when doctors submit new prescriptions
import org.springframework.web.bind.annotation.PostMapping;

// This imports @RequestBody to read incoming JSON prescription details into a Java object
import org.springframework.web.bind.annotation.RequestBody;

// This imports @RequestMapping to configure the base URL route for this controller
import org.springframework.web.bind.annotation.RequestMapping;

// This imports @RestController so Spring treats this class as a JSON REST API controller
import org.springframework.web.bind.annotation.RestController;

// This imports HashMap to safely adapt error response maps when returning Object responses
import java.util.HashMap;

// This imports Map for response return types
import java.util.Map;

// Marks this class as a REST API controller returning JSON responses
@RestController

// Sets base URL path using api.path from application.properties + "prescription"
@RequestMapping("${api.path}" + "prescription")

// Exposes REST API endpoints allowing doctors to issue and read patient prescriptions
public class PrescriptionController {

    // Stores a reference to PrescriptionService for MongoDB prescription storage
    private final PrescriptionService prescriptionService;

    // Stores a reference to shared Service for validating doctor tokens
    private final Service service;

    // Stores a reference to AppointmentService so issuing a prescription updates appointment status
    private final AppointmentService appointmentService;

    // Constructor injection: Spring automatically supplies all three services at startup
    public PrescriptionController(PrescriptionService prescriptionService,
                                  Service service,
                                  AppointmentService appointmentService) {

        // Save the injected PrescriptionService
        this.prescriptionService = prescriptionService;

        // Save the injected shared Service
        this.service = service;

        // Save the injected AppointmentService
        this.appointmentService = appointmentService;

    // Close the constructor
    }

    // 1. Endpoint allowing a doctor to save a prescription in MongoDB and mark the appointment Completed
    @PostMapping("/{token}")

    // Validates doctor token, saves the prescription, and marks the linked appointment status as Completed (1)
    public ResponseEntity<Map<String, String>> savePrescription(@Valid @RequestBody Prescription prescription,
                                                                @PathVariable String token) {

        // Verify that the requester holds a valid Doctor JWT token
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the unauthorized error response immediately
            return tokenCheck;

        // Close token check
        }

        // First attempt to save the prescription into MongoDB via PrescriptionService
        ResponseEntity<Map<String, String>> saveResponse = prescriptionService.savePrescription(prescription);

        // Only update the MySQL appointment status to Completed (1) if the prescription was actually saved
        if (saveResponse.getStatusCode().is2xxSuccessful() && prescription.getAppointmentId() != null) {

            // Mark the appointment status as 1 (Completed) in MySQL
            appointmentService.changeStatus(1, prescription.getAppointmentId());

        // Close status update check
        }

        // Return the response created by PrescriptionService (201 Created or 400 Bad Request)
        return saveResponse;

    // Close savePrescription
    }

    // 2. Endpoint allowing a doctor to retrieve prescriptions attached to an appointment ID
    @GetMapping("/{appointmentId}/{token}")

    // Validates doctor token and fetches prescriptions for the requested appointment ID
    public ResponseEntity<Map<String, Object>> getPrescription(@PathVariable Long appointmentId,
                                                               @PathVariable String token) {

        // Verify that the requester holds a valid Doctor JWT token
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return unauthorized error status and message safely wrapped inside an Object map
            return ResponseEntity.status(tokenCheck.getStatusCode()).body(new HashMap<>(tokenCheck.getBody()));

        // Close token check
        }

        // Token is valid: fetch prescriptions from MongoDB via PrescriptionService
        return prescriptionService.getPrescription(appointmentId);

    // Close getPrescription
    }

// Close PrescriptionController class
}
