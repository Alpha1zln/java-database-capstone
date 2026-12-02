// This tells Java which folder package this doctor service belongs to
package com.project.back_end.services;

// This imports Login DTO containing the doctor's login identifier (email) and password
import com.project.back_end.DTO.Login;

// This imports Appointment entity so we can inspect booked appointments on a specific date
import com.project.back_end.models.Appointment;

// This imports Doctor entity representing rows in the MySQL doctor table
import com.project.back_end.models.Doctor;

// This imports AppointmentRepository to fetch or delete appointments belonging to a doctor
import com.project.back_end.repo.AppointmentRepository;

// This imports DoctorRepository to perform CRUD and custom search queries on doctors
import com.project.back_end.repo.DoctorRepository;

// This imports HttpStatus to return clean HTTP status codes like 200 OK or 401 Unauthorized
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so login validation returns both HTTP status and JSON token
import org.springframework.http.ResponseEntity;

// This imports @Service so Spring Boot manages this class as a business service component
import org.springframework.stereotype.Service;

// This imports @Transactional to keep Hibernate database sessions alive when reading lazy collections
import org.springframework.transaction.annotation.Transactional;

// This imports LocalDate to search appointments for a calendar date
import java.time.LocalDate;

// This imports LocalDateTime to mark exact start and end timestamps of a full day
import java.time.LocalDateTime;

// This imports LocalTime to build midnight and end-of-day times
import java.time.LocalTime;

// This imports DateTimeFormatter to compare appointment times cleanly against slot strings like "09:00"
import java.time.format.DateTimeFormatter;

// This imports ArrayList to build editable lists of available slots
import java.util.ArrayList;

// This imports HashMap to build JSON response maps
import java.util.HashMap;

// This imports List for returning lists of doctors or available time strings
import java.util.List;

// This imports Map for method return types
import java.util.Map;

// This imports Optional to safely check if a doctor ID exists in MySQL
import java.util.Optional;

// This imports Set to quickly track already-booked time slots
import java.util.Set;

// This imports Collectors to convert streams back into Lists and Sets
import java.util.stream.Collectors;

// Marks this class as a Spring-managed service component for doctor business logic
@Service

// Manages doctor CRUD operations, login authentication, availability checks, and multi-filter searching
public class DoctorService {

    // Stores a reference to the Doctor MySQL database repository
    private final DoctorRepository doctorRepository;

    // Stores a reference to the Appointment MySQL database repository
    private final AppointmentRepository appointmentRepository;

    // Stores a reference to TokenService so we can create JWT login tokens for doctors
    private final TokenService tokenService;

    // Constructor injection: Spring automatically hands over repositories and TokenService at startup
    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {

        // Save the injected Doctor repository
        this.doctorRepository = doctorRepository;

        // Save the injected Appointment repository
        this.appointmentRepository = appointmentRepository;

        // Save the injected TokenService
        this.tokenService = tokenService;

    // Close the constructor
    }

    // Helper method that forces Hibernate to load each doctor's availableTimes before closing DB session
    private List<Doctor> initializeDoctors(List<Doctor> doctors) {

        // Loop through every doctor returned by a query
        for (Doctor doctor : doctors) {

            // Check if the availableTimes list exists
            if (doctor.getAvailableTimes() != null) {

                // Touch .size() inside the active transaction so times stay loaded for JSON serialization
                doctor.getAvailableTimes().size();

            // Close null check
            }

        // End of doctor loop
        }

        // Return the initialized list of doctors
        return doctors;

    // Close initializeDoctors
    }

    // Helper method that checks if a doctor's time slot string belongs to AM (morning) or PM (afternoon)
    private boolean matchesAmOrPm(String slot, String amOrPm) {

        // Reject empty slots or empty search targets safely
        if (slot == null || amOrPm == null) {

            // Return false when data is missing
            return false;

        // Close null check
        }

        // Convert slot text to uppercase for clean case-insensitive checking
        String upperSlot = slot.toUpperCase();

        // Check if the slot string explicitly ends with AM or PM
        if (upperSlot.contains("AM") || upperSlot.contains("PM")) {

            // Return true if the slot contains the requested AM or PM text
            return upperSlot.contains(amOrPm.toUpperCase());

        // Close explicit AM/PM check
        }

        // Wrap hour parsing in try-catch in case a time string has an unusual format
        try {

            // Extract the starting hour digits before the colon (for example "09" from "09:00-10:00")
            int hour = Integer.parseInt(slot.trim().split(":")[0]);

            // If user requested morning (AM), match any hour before 12 noon
            if ("AM".equalsIgnoreCase(amOrPm)) {

                // Morning slots are 00:00 through 11:59
                return hour < 12;

            // If user requested afternoon/evening (PM), match hour 12 noon or later
            } else if ("PM".equalsIgnoreCase(amOrPm)) {

                // Afternoon/evening slots are 12:00 through 23:59
                return hour >= 12;

            // Close AM/PM check
            }

        // Ignore malformed hour strings without crashing the filter
        } catch (Exception ignored) {

            // Simply return false if the slot could not be read as a time
            return false;

        // Close try-catch block
        }

        // Default to false if filter keyword was neither AM nor PM
        return false;

    // Close matchesAmOrPm
    }

    // Keeps database transaction open to fetch doctor availability and booked appointments safely
    @Transactional(readOnly = true)

    // Finds open, unbooked time slots for a specific doctor on a chosen calendar date
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {

        // Look up the doctor by ID in MySQL
        Optional<Doctor> optionalDoctor = doctorRepository.findById(doctorId);

        // If no doctor exists with that ID, return an empty list
        if (optionalDoctor.isEmpty()) {

            // Return empty list cleanly
            return new ArrayList<>();

        // Close empty check
        }

        // Get the found Doctor object
        Doctor doctor = optionalDoctor.get();

        // Copy all working time slots assigned to this doctor (e.g., "09:00-10:00", "10:00-11:00")
        List<String> allSlots = doctor.getAvailableTimes() != null

                // Make a safe copy list if slots exist
                ? new ArrayList<>(doctor.getAvailableTimes())

                // Use empty list if doctor has no slots configured
                : new ArrayList<>();

        // Build start of day timestamp (00:00:00) for the chosen calendar date
        LocalDateTime start = date.atStartOfDay();

        // Build end of day timestamp (23:59:59.999...) for the chosen calendar date
        LocalDateTime end = date.atTime(LocalTime.MAX);

        // Query all appointments already booked for this doctor on that day
        List<Appointment> bookedAppointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);

        // Create a formatter that displays hour and minute like "09:00"
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        // Collect all already-booked start times (like "09:00", "14:00") into a fast lookup Set
        Set<String> bookedStartTimes = bookedAppointments.stream()

                // Convert each appointment's start time into "HH:mm" text
                .map(appt -> appt.getAppointmentTime().toLocalTime().format(timeFormatter))

                // Gather into a Set for instant lookup
                .collect(Collectors.toSet());

        // Filter out any time slot whose start time is already booked on that date
        return allSlots.stream()

                // Keep only slots whose start time (part before "-") is NOT in bookedStartTimes
                .filter(slot -> !bookedStartTimes.contains(slot.split("-")[0].trim()))

                // Collect and return the free slots
                .collect(Collectors.toList());

    // Close getDoctorAvailability
    }

    // Saves a new doctor into MySQL; returns 1 on success, -1 if email already exists, 0 on error
    public int saveDoctor(Doctor doctor) {

        // Wrap database save in try-catch
        try {

            // Check if any existing doctor already uses this email address
            Doctor existing = doctorRepository.findByEmail(doctor.getEmail());

            // If a duplicate doctor is found, return -1 to signal conflict
            if (existing != null) {

                // Conflict: doctor email already exists
                return -1;

            // Close duplicate check
            }

            // Persist the new doctor record into MySQL
            doctorRepository.save(doctor);

            // Return 1 to signal successful creation
            return 1;

        // Catch any unexpected database errors
        } catch (Exception e) {

            // Return 0 to signal internal failure
            return 0;

        // Close try-catch block
        }

    // Close saveDoctor
    }

    // Updates an existing doctor's details; returns 1 on success, -1 if not found, 0 on error
    public int updateDoctor(Doctor doctor) {

        // Wrap database update in try-catch
        try {

            // Check if the doctor exists in MySQL before attempting to overwrite
            if (doctor.getId() == null || !doctorRepository.existsById(doctor.getId())) {

                // Return -1 meaning doctor was not found
                return -1;

            // Close existence check
            }

            // Save the updated doctor entity into MySQL
            doctorRepository.save(doctor);

            // Return 1 meaning update succeeded
            return 1;

        // Catch any unexpected database errors
        } catch (Exception e) {

            // Return 0 meaning internal error occurred
            return 0;

        // Close try-catch block
        }

    // Close updateDoctor
    }

    // Keeps transaction open so doctor availableTimes load completely
    @Transactional(readOnly = true)

    // Retrieves a list of all registered doctors in the clinic
    public List<Doctor> getDoctors() {

        // Query every doctor from MySQL and eagerly initialize their working times
        return initializeDoctors(doctorRepository.findAll());

    // Close getDoctors
    }

    // Wraps delete operations in a transaction so appointments and doctor delete together cleanly
    @Transactional

    // Deletes a doctor and all their linked appointments; returns 1 on success, -1 if missing, 0 on error
    public int deleteDoctor(long id) {

        // Wrap deletion in try-catch
        try {

            // Verify whether the doctor ID exists in MySQL
            if (!doctorRepository.existsById(id)) {

                // Return -1 meaning doctor was not found
                return -1;

            // Close existence check
            }

            // First remove all appointments linked to this doctor to satisfy database foreign keys
            appointmentRepository.deleteAllByDoctorId(id);

            // Delete the doctor record itself from MySQL
            doctorRepository.deleteById(id);

            // Return 1 meaning deletion succeeded
            return 1;

        // Catch any unexpected database errors
        } catch (Exception e) {

            // Return 0 meaning internal error occurred
            return 0;

        // Close try-catch block
        }

    // Close deleteDoctor
    }

    // Checks a doctor's email and password and issues a JWT token if valid
    public ResponseEntity<Map<String, String>> validateDoctor(Login login) {

        // Create an empty map for our JSON reply
        Map<String, String> response = new HashMap<>();

        // Wrap credential verification in try-catch
        try {

            // Search for the doctor in MySQL using their login identifier (email)
            Doctor doctor = doctorRepository.findByEmail(login.getIdentifier());

            // If no doctor exists with that email OR the typed password does not match
            if (doctor == null || !doctor.getPassword().equals(login.getPassword())) {

                // Add an invalid login message
                response.put("message", "Invalid email or password.");

                // Return 401 Unauthorized status
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            // Close credential check
            }

            // Generate a signed 7-day JWT token carrying the doctor's email
            String token = tokenService.generateToken(doctor.getEmail());

            // Place the token into the response body under key "token"
            response.put("token", token);

            // Return 200 OK status with the login token
            return ResponseEntity.status(HttpStatus.OK).body(response);

        // Catch any unexpected server errors
        } catch (Exception e) {

            // Add error explanation to response
            response.put("message", "Internal server error during login.");

            // Return 500 Internal Server Error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        // Close try-catch block
        }

    // Close validateDoctor
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Searches doctors matching a partial name and returns them wrapped inside a Map under key "doctors"
    public Map<String, Object> findDoctorByName(String name) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // Search doctors by partial name and initialize their available times
        List<Doctor> doctors = initializeDoctors(doctorRepository.findByNameLike(name));

        // Store the matching list under key "doctors"
        result.put("doctors", doctors);

        // Return the result map
        return result;

    // Close findDoctorByName
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Filters doctors by all three criteria: partial name, medical specialty, and AM/PM shift time
    public Map<String, Object> filterDoctorsByNameSpecilityandTime(String name, String specialty, String amOrPm) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // First query MySQL for doctors matching both partial name and specialty
        List<Doctor> matchingDoctors = initializeDoctors(

                // Run case-insensitive search on name and specialty
                doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty)

        // Close repository call
        );

        // Narrow those matching doctors further by AM or PM availability
        List<Doctor> filtered = filterDoctorByTime(matchingDoctors, amOrPm);

        // Store final filtered list under key "doctors"
        result.put("doctors", filtered);

        // Return the result map
        return result;

    // Close filterDoctorsByNameSpecilityandTime
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Filters doctors by partial name and AM/PM availability
    public Map<String, Object> filterDoctorByNameAndTime(String name, String amOrPm) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // First search doctors matching the partial name
        List<Doctor> matchingDoctors = initializeDoctors(doctorRepository.findByNameLike(name));

        // Filter those doctors by AM or PM shift availability
        List<Doctor> filtered = filterDoctorByTime(matchingDoctors, amOrPm);

        // Store final filtered list under key "doctors"
        result.put("doctors", filtered);

        // Return the result map
        return result;

    // Close filterDoctorByNameAndTime
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Filters doctors by both partial name and exact medical specialty
    public Map<String, Object> filterDoctorByNameAndSpecility(String name, String specilty) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // Run case-insensitive query for name and specialty and initialize available times
        List<Doctor> doctors = initializeDoctors(

                // Query matching doctors
                doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specilty)

        // Close repository call
        );

        // Store matching list under key "doctors"
        result.put("doctors", doctors);

        // Return the result map
        return result;

    // Close filterDoctorByNameAndSpecility
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Filters doctors by medical specialty and AM/PM shift time
    public Map<String, Object> filterDoctorByTimeAndSpecility(String specilty, String amOrPm) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // Fetch doctors matching the medical specialty
        List<Doctor> matchingDoctors = initializeDoctors(doctorRepository.findBySpecialtyIgnoreCase(specilty));

        // Further filter by AM or PM availability
        List<Doctor> filtered = filterDoctorByTime(matchingDoctors, amOrPm);

        // Store final filtered list under key "doctors"
        result.put("doctors", filtered);

        // Return the result map
        return result;

    // Close filterDoctorByTimeAndSpecility
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Filters doctors strictly by medical specialty (ignoring letter casing)
    public Map<String, Object> filterDoctorBySpecility(String specialty) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // Query doctors with matching specialty and initialize working times
        List<Doctor> doctors = initializeDoctors(doctorRepository.findBySpecialtyIgnoreCase(specialty));

        // Store matching list under key "doctors"
        result.put("doctors", doctors);

        // Return the result map
        return result;

    // Close filterDoctorBySpecility
    }

    // Keeps transaction open for lazy time slot initialization
    @Transactional(readOnly = true)

    // Filters all doctors in the clinic by their AM or PM shift availability
    public Map<String, Object> filterDoctorsByTime(String amOrPm) {

        // Create a result map for JSON response
        Map<String, Object> result = new HashMap<>();

        // Fetch every doctor in the clinic and initialize working times
        List<Doctor> allDoctors = initializeDoctors(doctorRepository.findAll());

        // Keep only doctors who have at least one slot during the chosen AM or PM period
        List<Doctor> filtered = filterDoctorByTime(allDoctors, amOrPm);

        // Store final filtered list under key "doctors"
        result.put("doctors", filtered);

        // Return the result map
        return result;

    // Close filterDoctorsByTime
    }

    // Private helper method that filters and sorts a list of doctors by matching AM or PM time slots
    private List<Doctor> filterDoctorByTime(List<Doctor> doctors, String amOrPm) {

        // Filter doctors with at least 1 matching slot, then put doctors with the MOST matching slots first
        return doctors.stream()

                // Check each doctor's available time slots using our matchesAmOrPm helper
                .filter(doctor -> doctor.getAvailableTimes() != null

                        // Keep doctors who have at least one slot during the chosen AM or PM period
                        && doctor.getAvailableTimes().stream().anyMatch(slot -> matchesAmOrPm(slot, amOrPm)))

                // Sort descending so doctors specializing in AM (or PM) slots appear right at the top
                .sorted((d1, d2) -> Long.compare(

                        // Count how many slots Doctor 2 has matching AM or PM
                        d2.getAvailableTimes().stream().filter(slot -> matchesAmOrPm(slot, amOrPm)).count(),

                        // Count how many slots Doctor 1 has matching AM or PM
                        d1.getAvailableTimes().stream().filter(slot -> matchesAmOrPm(slot, amOrPm)).count()

                // Close Comparator lambda
                ))

                // Collect filtered and sorted doctors into a new List
                .collect(Collectors.toList());

    // Close private filterDoctorByTime
    }

// Close the DoctorService class
}
