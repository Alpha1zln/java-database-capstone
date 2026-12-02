// This tells Java which folder package this doctor web controller belongs to
package com.project.back_end.controllers;

// This imports Login DTO containing doctor email (identifier) and password
import com.project.back_end.DTO.Login;

// This imports Doctor database entity class
import com.project.back_end.models.Doctor;

// This imports DoctorService to execute doctor CRUD, login, and availability queries
import com.project.back_end.services.DoctorService;

// This imports our shared coordinator Service class for token checks and smart doctor filtering
import com.project.back_end.services.Service;

// This imports @Valid so Spring automatically 
// checks validation annotations on incoming Doctor data
import jakarta.validation.Valid;

// This imports HttpStatus to return clear HTTP codes 
// like 200 OK, 201 Created, or 409 Conflict
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so endpoints return 
// both HTTP status codes and JSON payloads
import org.springframework.http.ResponseEntity;

// This imports @DeleteMapping to handle HTTP DELETE requests when deleting a doctor
import org.springframework.web.bind.annotation.DeleteMapping;

// This imports @GetMapping to handle HTTP GET requests when fetching or filtering doctors
import org.springframework.web.bind.annotation.GetMapping;

// This imports @PathVariable to capture values directly from URL route segments
import org.springframework.web.bind.annotation.PathVariable;

// This imports @PostMapping to handle HTTP POST requests when adding or logging in doctors
import org.springframework.web.bind.annotation.PostMapping;

// This imports @PutMapping to handle HTTP PUT requests when updating doctor profiles
import org.springframework.web.bind.annotation.PutMapping;

// This imports @RequestBody to automatically convert incoming JSON data into Java objects
import org.springframework.web.bind.annotation.RequestBody;

// This imports @RequestMapping to configure the base URL route for this controller
import org.springframework.web.bind.annotation.RequestMapping;

// This imports @RestController so Spring treats this class as a JSON REST API controller
import org.springframework.web.bind.annotation.RestController;

// This imports LocalDate so date strings in URLs convert directly into Java calendar dates
import java.time.LocalDate;

// This imports HashMap to assemble JSON response maps cleanly
import java.util.HashMap;

// This imports List to wrap lists of doctors or available time strings
import java.util.List;

// This imports Map for response return types
import java.util.Map;

// Marks this class as a REST API controller returning JSON responses
@RestController

// Sets base URL path using api.path from application.properties + "doctor"
@RequestMapping("${api.path}" + "doctor")

// Exposes REST API endpoints for managing, searching, authenticating, and checking doctor availability
public class DoctorController {

    // Stores a reference to DoctorService for doctor business operations
    private final DoctorService doctorService;

    // Stores a reference to shared Service for token checks and multi-filter routing
    private final Service service;

    // Constructor injection: Spring automatically supplies both services at startup
    public DoctorController(DoctorService doctorService, Service service) {

        // Save the injected DoctorService
        this.doctorService = doctorService;

        // Save the injected shared Service
        this.service = service;

    // Close the constructor
    }

    // 1. Endpoint to check open time slots for a doctor on a given calendar date
    @GetMapping("/availability/{user}/{doctorId}/{date}/{token}")

    // Validates the requester's token and returns open appointment slots for the chosen doctor and date
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(@PathVariable String user,
                                                                     @PathVariable Long doctorId,
                                                                     @PathVariable LocalDate date,
                                                                     @PathVariable String token) {

        // Verify that the provided token is valid for the stated user role (admin, doctor, or patient)
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, user);

        // If the token failed verification
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the error status and message wrapped inside an Object map
            return ResponseEntity.status(tokenCheck.getStatusCode()).body(new HashMap<>(tokenCheck.getBody()));

        // Close token check
        }

        // Fetch available unbooked slots from DoctorService
        List<String> availability = doctorService.getDoctorAvailability(doctorId, date);

        // Create a response map to hold the slots
        Map<String, Object> response = new HashMap<>();

        // Store the available slots list under key "availability"
        response.put("availability", availability);

        // Return 200 OK status with the available time slots
        return ResponseEntity.status(HttpStatus.OK).body(response);

    // Close getDoctorAvailability
    }

    // 2. Endpoint to retrieve a list of all registered doctors in the clinic
    @GetMapping

    // Returns every doctor wrapped inside a JSON map under the "doctors" key
    public ResponseEntity<Map<String, Object>> getDoctor() {

        // Create a response map
        Map<String, Object> response = new HashMap<>();

        // Fetch all doctors from DoctorService and store under key "doctors"
        response.put("doctors", doctorService.getDoctors());

        // Return 200 OK status with the full doctors list
        return ResponseEntity.status(HttpStatus.OK).body(response);

    // Close getDoctor
    }

    // 3. Endpoint allowing an Admin to register a brand new doctor in the clinic
    @PostMapping("/{token}")

    // Validates the Admin token, checks duplicates, and saves the new doctor to MySQL
    public ResponseEntity<Map<String, String>> saveDoctor(@Valid @RequestBody Doctor doctor,
                                                          @PathVariable String token) {

        // Create an empty map for our status message
        Map<String, String> response = new HashMap<>();

        // Verify that the requester holds a valid Admin token
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "admin");

        // If the token is invalid or not an Admin token
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return the unauthorized error response immediately
            return tokenCheck;

        // Close admin check
        }

        // Attempt to save the new doctor via DoctorService (1=saved, -1=duplicate, 0=error)
        int result = doctorService.saveDoctor(doctor);

        // If saved successfully
        if (result == 1) {

            // Put success confirmation text
            response.put("message", "Doctor added to db");

            // Return 201 Created status
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        // If a doctor with the same email already exists
        } else if (result == -1) {

            // Put duplicate conflict text
            response.put("message", "Doctor already exists");

            // Return 409 Conflict status
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        // Close result checks
        }

        // Handle internal server error (result == 0)
        response.put("message", "Some internal error occurred");

        // Return 500 Internal Server Error status
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

    // Close saveDoctor
    }

    // 4. Endpoint handling Doctor login authentication requests
    @PostMapping("/login")

    // Reads Doctor credentials (identifier + password) and returns a JWT token if valid
    public ResponseEntity<Map<String, String>> doctorLogin(@RequestBody Login login) {

        // Delegate credential verification and JWT generation to DoctorService
        return doctorService.validateDoctor(login);

    // Close doctorLogin
    }

    // 5. Endpoint allowing an Admin to update an existing doctor's profile
    @PutMapping("/{token}")

    // Validates Admin token and updates the doctor record in MySQL
    public ResponseEntity<Map<String, String>> updateDoctor(@Valid @RequestBody Doctor doctor,
                                                            @PathVariable String token) {

        // Create an empty map for our status message
        Map<String, String> response = new HashMap<>();

        // Verify that the requester holds a valid Admin token
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "admin");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return unauthorized error response
            return tokenCheck;

        // Close token check
        }

        // Attempt to update the doctor via DoctorService (1=updated, -1=not found, 0=error)
        int result = doctorService.updateDoctor(doctor);

        // If update succeeded
        if (result == 1) {

            // Put update confirmation text
            response.put("message", "Doctor updated");

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // If no doctor exists with that ID
        } else if (result == -1) {

            // Put not-found text
            response.put("message", "Doctor not found");

            // Return 404 Not Found status
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

        // Close result checks
        }

        // Handle internal error
        response.put("message", "Some internal error occurred");

        // Return 500 Internal Server Error status
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

    // Close updateDoctor
    }

    // 6. Endpoint allowing an Admin to delete a doctor and their appointments by ID
    @DeleteMapping("/{id}/{token}")

    // Validates Admin token and deletes the doctor from MySQL
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable long id,
                                                            @PathVariable String token) {

        // Create an empty map for our status message
        Map<String, String> response = new HashMap<>();

        // Verify that the requester holds a valid Admin token
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "admin");

        // If token validation fails
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {

            // Return unauthorized error response
            return tokenCheck;

        // Close token check
        }

        // Attempt to delete the doctor via DoctorService (1=deleted, -1=not found, 0=error)
        int result = doctorService.deleteDoctor(id);

        // If deletion succeeded
        if (result == 1) {

            // Put deletion confirmation text
            response.put("message", "Doctor deleted successfully");

            // Return 200 OK status
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // If no doctor exists with that ID
        } else if (result == -1) {

            // Put not-found error text
            response.put("message", "Doctor not found with id");

            // Return 404 Not Found status
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

        // Close result checks
        }

        // Handle internal error
        response.put("message", "Some internal error occurred");

        // Return 500 Internal Server Error status
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

    // Close deleteDoctor
    }

    // 7. Endpoint to filter doctors by name, AM/PM shift time, and medical specialty
    @GetMapping("/filter/{name}/{time}/{speciality}")

    // Delegates smart multi-criteria filtering to Service and returns matching doctors
    public ResponseEntity<Map<String, Object>> filter(@PathVariable String name,
                                                      @PathVariable String time,
                                                      @PathVariable String speciality) {

        // Ask shared Service to match any combination of name, specialty, and shift time
        Map<String, Object> filteredDoctors = service.filterDoctor(name, speciality, time);

        // Return 200 OK status with the matching doctors map
        return ResponseEntity.status(HttpStatus.OK).body(filteredDoctors);

    // Close filter
    }

// Close DoctorController class
}
