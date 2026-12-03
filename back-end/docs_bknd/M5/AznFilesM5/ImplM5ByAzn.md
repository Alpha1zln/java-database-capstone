
# M5

**********************************************************
# UNIT 1
************************************************

------------------------------------------------------------------
------------------------------------------------------------------
# CH1 - UT1 - M5

Module 5 — Unit 1: REST Endpoints with Spring Boot
🏥 Chapters 1–4: Backend Architecture & Creating DTOs
🌟 Part 1: Overview of Chapters 1–3 (Architecture & Spring Security Recap)
Spring Boot vs. Spring Framework:
🛋️ Layman: Spring Framework is buying raw bricks and wood to build a house manually; Spring Boot is a pre-wired smart kit where the server (Tomcat), database connections, and web routing work out of the box.
💻 Simple Tech: Uses @SpringBootApplication (auto-configuration + component scanning + configuration) and pom.xml starters to eliminate boilerplate setup.
👔 Interview (IVW): "Spring Boot simplifies cloud-native Java development through opinionated auto-configuration, embedded servlet containers, and clean layered separation of concerns."
Spring MVC & Layered Architecture:
Controller (@RestController): Receives HTTP JSON requests and validates inputs (@Valid).
Service (@Service): Contains business rules, JWT token checks, and DTO conversions.
Repository (@Repository): Talks directly to MySQL (JpaRepository) and MongoDB (MongoRepository).
DTO (DTO/): Messenger objects carrying only safe, needed fields between frontend and backend.
Security Essentials: Authentication verifies identity; Authorization checks role permissions; CSRF tricks a browser cookie into making unwanted actions (protected via CSRF tokens in stateful forms or stateless JWT headers in REST APIs); BCryptPasswordEncoder hashes passwords before storing them.
📂 File 1: AppointmentDTO.java (Appointment Messenger Object)

File Location: AppointmentDTO.java

🔹 Chunk 1: Package & Date/Time Imports
java
package com.project.back_end.DTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
public class AppointmentDTO {
🛋️ Layman Language:
We put this file into the DTO folder and bring in Java's calendar (LocalDate), clock (LocalTime), and combined date-clock (LocalDateTime) tools so we can easily track appointment times. Notice there is no @Entity tag because this is only a transfer slip, not a database table!
💻 Simple Tech Language:
Declares package com.project.back_end.DTO, imports java.time classes, and opens the AppointmentDTO POJO class.
👔 Interview Language (IVW):
"Defines a non-persistent Data Transfer Object decoupled from JPA entity graphs, utilizing the immutable Java 8 java.time API for temporal fields."
🔹 Chunk 2: Core Appointment, Doctor & Patient Fields
java
    private Long id;
    private Long doctorId;
    private String doctorName;
    private Long patientId;
    private String patientName;
    private String patientEmail;
    private String patientPhone;
    private String patientAddress;
    private LocalDateTime appointmentTime;
    private int status;
🛋️ Layman Language:
Instead of sending the entire heavy Doctor folder and entire Patient folder (which could accidentally include passwords or endless loops), we copy just the useful contact details onto one neat slip: Appointment ID, Doctor ID & Name, Patient ID, Name, Email, Phone, Address, Start Time, and Status (0 = Scheduled, 1 = Completed).
💻 Simple Tech Language:
Defines 10 private fields flattening relational entity attributes (Doctor and Patient details) alongside appointment identifiers, timestamp, and numeric status.
👔 Interview Language (IVW):
"Flattens nested relational associations (@ManyToOne Doctor/Patient) into scalar DTO properties, preventing Jackson circular serialization and avoiding N+1 or LazyInitializationException issues."
🔹 Chunk 3: Derived Date, Time & End-Time Fields
java
    private LocalDate appointmentDate;
    private LocalTime appointmentTimeOnly;
    private LocalDateTime endTime;
🛋️ Layman Language:
Three smart helper fields calculated automatically for the frontend: one shows just the calendar day, one shows just the clock time, and one shows when the 1-hour appointment ends.
💻 Simple Tech Language:
Declares three derived temporal fields populated automatically during object construction from appointmentTime.
👔 Interview Language (IVW):
"Pre-computes derived presentation attributes server-side so frontend components receive ready-to-render date, start-time, and slot-end intervals without redundant client parsing."
🔹 Chunk 4: Constructor with Automatic Time Calculations
java
    public AppointmentDTO(Long id, Long doctorId, String doctorName, Long patientId, String patientName,
                          String patientEmail, String patientPhone, String patientAddress,
                          LocalDateTime appointmentTime, int status) {
        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.patientId = patientId;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.patientPhone = patientPhone;
        this.patientAddress = patientAddress;
        this.appointmentTime = appointmentTime;
        this.status = status;
        if (appointmentTime != null) {
            this.appointmentDate = appointmentTime.toLocalDate();
            this.appointmentTimeOnly = appointmentTime.toLocalTime();
            this.endTime = appointmentTime.plusHours(1);
        }
    }
🛋️ Layman Language:
When we fill out this slip with the 10 main details, the constructor automatically checks the start time, splits out the date (toLocalDate()), splits out the clock time (toLocalTime()), and adds 1 hour (plusHours(1)) to figure out endTime!
💻 Simple Tech Language:
Parameterized constructor initializes all 10 core properties and, guarded by a null check on appointmentTime, computes appointmentDate, appointmentTimeOnly, and endTime (1-hour duration).
👔 Interview Language (IVW):
"Enforces invariant consistency at instantiation time, deriving presentation metadata deterministically while guarding against NullPointerException on partial test fixtures."
🔹 Chunk 5: Public Getter Methods
java
    public Long getId() { return id; }
    public Long getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public Long getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getPatientEmail() { return patientEmail; }
    public String getPatientPhone() { return patientPhone; }
    public String getPatientAddress() { return patientAddress; }
    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public int getStatus() { return status; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public LocalTime getAppointmentTimeOnly() { return appointmentTimeOnly; }
    public LocalDateTime getEndTime() { return endTime; }
🛋️ Layman Language:
Thirteen small "window openings" (get...) so Spring Boot can read every value inside this slip and turn it into JSON text to send to the web page.
💻 Simple Tech Language:
Exposes standard public JavaBean getter methods for all 13 fields, enabling automatic Jackson JSON serialization in @RestController responses.
👔 Interview Language (IVW):
"Follows JavaBean encapsulation conventions; read-only public accessors expose immutable appointment snapshot properties for Jackson marshaling."
📂 File 2: Login.java (Authentication Request DTO)

File Location: Login.java

🔹 Chunk 1: Class & Credential Fields
java
package com.project.back_end.DTO;
public class Login {
    private String identifier;
    private String password;
🛋️ Layman Language:
Think of Login like a front-gate sign-in card. Instead of making separate cards for email vs. username, identifier holds whichever ID you use (email for Doctor/Patient, username for Admin), and password holds your secret passcode.
💻 Simple Tech Language:
Defines the Login DTO POJO in com.project.back_end.DTO with two private String properties: identifier and password. Relies on Java's default no-arg constructor for JSON deserialization.
👔 Interview Language (IVW):
"Models a unified authentication request payload (identifier + password) capable of authenticating heterogeneous user realms (email-based vs. username-based principals) without database persistence."
🔹 Chunk 2: Getters & Setters for JSON Deserialization
java
    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
🛋️ Layman Language:
When the website sends JSON login data, Spring Boot uses setIdentifier and setPassword to fill in the card, and our security service uses getIdentifier and getPassword to check whether the credentials match!
💻 Simple Tech Language:
Standard getters and setters enabling Jackson (@RequestBody) to deserialize incoming JSON payloads into Java fields and allowing service methods to read credentials.
👔 Interview Language (IVW):
"Provides standard mutators and accessors required by Spring Web's MappingJackson2HttpMessageConverter for bidirectional JSON data binding on login endpoints."
✅ Verification & Documentation Summary
Item	Path / Command	Result
AppointmentDTO.java	AppointmentDTO.java	✅ Implemented with line-by-line simple comments & blank line spacing
Login.java	Login.java	✅ Implemented with line-by-line simple comments & blank line spacing
Maven Build Check	mvn compile (in back-end/)	✅ BUILD SUCCESS — 28 source files compiled cleanly with Java 17
M5 Implementation Doc	ImplM5.md	✅ Updated with Ch 1–4 overview & DTO specs
M5 Theory Doc	basicThryM5.md	✅ Added Spring Boot, MVC, Security & DTO notes

------------------------------------------------------------------

Module 5 — Unit 1: REST Endpoints with Spring Boot
🏥 Chapter 4: Creating Repositories (MySQL JPA & MongoDB)

All 5 repository interfaces have been implemented with 1–2 lines of simple layman comments above every line and blank line spacing, and verified with mvn compile (BUILD SUCCESS).

📂 Repository 1: AdminRepository.java (Admin Database Access)

File Location: AdminRepository.java

🔹 Chunk 1: Repository Declaration & Derived Query
java
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Admin findByUsername(String username);
}
🛋️ Layman Language:
Imagine an Admin filing cabinet. By simply inheriting from JpaRepository, Spring Boot hands us free clerks who already know how to Save, Update, Delete, and Count admins without us writing any SQL! Adding findByUsername tells the clerk: "When we hand you a username, find that Admin's folder."
💻 Simple Tech Language:
@Repository marks this as a Spring Data JPA data-access bean. Extending JpaRepository<Admin, Long> gives standard CRUD operations for the Admin entity whose primary key is Long. findByUsername is a Spring Data derived query that auto-generates SELECT * FROM admin WHERE username = ?.
👔 Interview Language (IVW):
"Leverages Spring Data JPA's proxy-based repository abstraction to inherit boilerplate CRUD persistence and derive type-safe JPQL queries directly from method signature semantics."
📂 Repository 2: AppointmentRepository.java (Appointment Queries & Joins)

File Location: AppointmentRepository.java

🔹 Chunk 1: Fetching Doctor Appointments in a Date/Time Window
java
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.doctor d LEFT JOIN FETCH d.availableTimes WHERE d.id = :doctorId AND a.appointmentTime BETWEEN :start AND :end")
    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(
            @Param("doctorId") Long doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
🛋️ Layman Language:
When a doctor checks their calendar for a day, we grab all their bookings between morning (start) and night (end). LEFT JOIN FETCH means: "Bring the doctor's profile and available time slots along in one single trip so the database doesn't have to walk back and forth multiple times!"
💻 Simple Tech Language:
Uses custom JPQL with LEFT JOIN FETCH to eagerly load a.doctor and d.availableTimes in one SQL query, filtering by doctorId and appointmentTime BETWEEN :start AND :end. @Param binds Java arguments to named JPQL parameters.
👔 Interview Language (IVW):
"Eliminates the Hibernate N+1 query bottleneck and LazyInitializationException by eagerly fetching @ManyToOne (doctor) and @ElementCollection (availableTimes) associations via JPQL LEFT JOIN FETCH within a single round-trip."
🔹 Chunk 2: Doctor Appointments Filtered by Patient Name & Time Range
java
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.doctor d LEFT JOIN FETCH d.availableTimes LEFT JOIN FETCH a.patient p WHERE d.id = :doctorId AND LOWER(p.name) LIKE LOWER(CONCAT('%', :patientName, '%')) AND a.appointmentTime BETWEEN :start AND :end")
    List<Appointment> findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
            @Param("doctorId") Long doctorId,
            @Param("patientName") String patientName,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
🛋️ Layman Language:
If a doctor types "john" into their dashboard search bar, LOWER(...) converts both the database name and "john" to lowercase, and CONCAT('%', :patientName, '%') finds any patient whose name contains "john" (like "John Doe" or "Johnny").
💻 Simple Tech Language:
Performs a case-insensitive partial LIKE match on patient.name combined with doctorId and appointmentTime range filters, eagerly joining doctor, availableTimes, and patient.
👔 Interview Language (IVW):
"Combines JPQL eager association fetching with case-normalized wildcard pattern matching (LOWER + CONCAT) for responsive doctor dashboard search filtering."
🔹 Chunk 3: Deleting All Appointments for a Doctor & Patient Lookup
java
    @Modifying
    @Transactional
    @Query("DELETE FROM Appointment a WHERE a.doctor.id = :doctorId")
    void deleteAllByDoctorId(@Param("doctorId") Long doctorId);
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByPatient_IdAndStatusOrderByAppointmentTimeAsc(Long patientId, int status);
🛋️ Layman Language:
If an Admin fires/deletes a doctor, deleteAllByDoctorId safely deletes all of that doctor's bookings first inside a protected safety bubble (@Transactional) so nothing breaks. Meanwhile, findByPatientId fetches all bookings for a patient, and findByPatient_IdAndStatusOrderByAppointmentTimeAsc grabs only upcoming or finished bookings sorted earliest-first.
💻 Simple Tech Language:
@Modifying and @Transactional enable bulk JPQL DELETE execution with automatic rollback protection. The two findByPatient... methods use Spring Data derived query conventions for equality checks and ascending sorting by appointmentTime.
👔 Interview Language (IVW):
"Enforces referential integrity during cascade doctor deletions via atomic bulk JPQL DML (@Modifying + @Transactional), alongside derived Spring Data queries with deterministic chronological ordering."
🔹 Chunk 4: Filtering Patient Appointments by Doctor Name & Status + Status Update
java
    @Query("SELECT a FROM Appointment a WHERE LOWER(a.doctor.name) LIKE LOWER(CONCAT('%', :doctorName, '%')) AND a.patient.id = :patientId")
    List<Appointment> filterByDoctorNameAndPatientId(@Param("doctorName") String doctorName, @Param("patientId") Long patientId);
    @Query("SELECT a FROM Appointment a WHERE LOWER(a.doctor.name) LIKE LOWER(CONCAT('%', :doctorName, '%')) AND a.patient.id = :patientId AND a.status = :status")
    List<Appointment> filterByDoctorNameAndPatientIdAndStatus(@Param("doctorName") String doctorName, @Param("patientId") Long patientId, @Param("status") int status);
    @Modifying
    @Transactional
    @Query("UPDATE Appointment a SET a.status = :status WHERE a.id = :id")
    void updateStatus(@Param("status") int status, @Param("id") long id);
🛋️ Layman Language:
Lets a patient search their appointment history by typing a doctor's name (like "smith") and optionally choosing only scheduled (0) or completed (1) visits. updateStatus quickly flips a booking's status from Scheduled to Completed when the doctor writes a prescription!
💻 Simple Tech Language:
Custom JPQL queries filtering across the a.doctor.name association with LOWER/CONCAT and optional a.status equality. Includes an atomic @Modifying @Transactional UPDATE query for status transitions.
👔 Interview Language (IVW):
"Provides targeted JPQL projection predicates across entity relationships and optimizes single-column state transitions (updateStatus) via direct JPQL UPDATE statements without full entity hydration."
📂 Repository 3: DoctorRepository.java (Doctor Search & Filtering)

File Location: DoctorRepository.java

🔹 Chunk 1: Email Lookup & Pattern-Matched Search Queries
java
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Doctor findByEmail(String email);
    @Query("SELECT d FROM Doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")
    List<Doctor> findByNameLike(@Param("name") String name);
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) AND LOWER(d.specialty) = LOWER(:specialty)")
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(@Param("name") String name, @Param("specialty") String specialty);
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);
}
🛋️ Layman Language:
Four search clerks for finding doctors:
findByEmail: Looks up a doctor by exact email (used during Doctor Login).
findByNameLike: Finds doctors whose name contains a typed text chunk.
findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase: Matches both partial doctor name AND medical specialty (ignoring capitals/lowercase).
findBySpecialtyIgnoreCase: Lists everyone in a specialty like "cardiologist" or "Cardiologist".
💻 Simple Tech Language:
Extends JpaRepository<Doctor, Long>. Combines derived methods (findByEmail, findBySpecialtyIgnoreCase) with custom JPQL LIKE CONCAT(...) and case-normalized LOWER(...) search queries.
👔 Interview Language (IVW):
"Blends Spring Data derived queries for unique-key authentication lookup with custom JPQL wildcard filters to support multi-attribute doctor directory filtering."
📂 Repository 4: PatientRepository.java (Patient Identification)

File Location: PatientRepository.java

🔹 Chunk 1: Email & Duplicate Phone/Email Check
java
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Patient findByEmail(String email);
    Patient findByEmailOrPhone(String email, String phone);
}
🛋️ Layman Language:
Two quick reception checks:
findByEmail: Finds a patient's folder when they log in with their email.
findByEmailOrPhone: Before registering a brand new patient, checks if someone already signed up using that email OR that mobile phone number so we never create duplicate accounts!
💻 Simple Tech Language:
Extends JpaRepository<Patient, Long>. Declares two Spring Data derived query methods mapping directly to WHERE email = ? and WHERE email = ? OR phone = ?.
👔 Interview Language (IVW):
"Enforces uniqueness validation and authentication lookup through Spring Data compound property resolution (Or operator), preventing duplicate patient entity persistence."
📂 Repository 5: PrescriptionRepository.java (MongoDB NoSQL Access)

File Location: PrescriptionRepository.java

🔹 Chunk 1: MongoDB Collection Repository
java
@Repository
public interface PrescriptionRepository extends MongoRepository<Prescription, String> {
    List<Prescription> findByAppointmentId(Long appointmentId);
}
🛋️ Layman Language:
Remember, prescriptions live in MongoDB (flexible JSON documents with text IDs) instead of MySQL tables! By extending MongoRepository<Prescription, String>, Spring automatically handles MongoDB document lookups. findByAppointmentId pulls out all prescriptions linked to a specific MySQL appointment number.
💻 Simple Tech Language:
Extends MongoRepository<Prescription, String> (since MongoDB _id is a hexadecimal String). Spring Data MongoDB auto-generates the query { "appointmentId": ? } from findByAppointmentId(Long appointmentId).
👔 Interview Language (IVW):
"Bridges the polyglot persistence layer by mapping Prescription MongoDB documents via MongoRepository and resolving cross-database foreign references through the indexed appointmentId scalar."
✅ Compilation & Documentation Verification
File	Database	Build Check (mvn compile)	Comments & Spacing
AdminRepository.java	MySQL (JPA)	✅ Compiled	✅ Line-by-line simple comments + spacing
AppointmentRepository.java	MySQL (JPA)	✅ Compiled	✅ Line-by-line simple comments + spacing
DoctorRepository.java	MySQL (JPA)	✅ Compiled	✅ Line-by-line simple comments + spacing
PatientRepository.java	MySQL (JPA)	✅ Compiled	✅ Line-by-line simple comments + spacing
PrescriptionRepository.java	MongoDB	✅ Compiled	✅ Line-by-line simple comments + spacing
ImplM5.md	Docs	✅ Updated	Added Repository summary table
basicThryM5.md	Theory	✅ Updated	Added JPA, JPQL & LEFT JOIN FETCH notes

Send the next section of Chapter 4 (Services & Controllers) whenever you're ready!





------------------------------------------------------------------
------------------------------------------------------------------



Module 5 — Unit 1: REST Endpoints with Spring Boot
🏥 Chapter 4: Creating All 6 Services

All 6 service classes have been implemented with simple layman comments above every line, blank line spacing, and verified with mvn compile (BUILD SUCCESS).

🗺️ Clean Dependency Flow (Zero Circular Dependencies)
📂 1. TokenService.java (JWT Security Badge Maker)

File Location: TokenService.java

🔹 Key Chunks: Signing, Generating & Validating JWT Tokens
java
private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
}
public String generateToken(String identifier) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + 1000L * 60 * 60 * 24 * 7);
    return Jwts.builder()
            .subject(identifier)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(getSigningKey())
            .compact();
}
java
public String extractEmail(String token) {
    return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
}
🛋️ Layman Language:
Imagine a laser-stamped hospital security badge. When you log in, generateToken writes your name (subject), today's date (issuedAt), and a 7-day expiry (expiration), then locks it with the hospital's secret wax seal (getSigningKey). Later, extractEmail checks the wax seal to make sure nobody forged it, and reads your identity back! validateToken double-checks whether that identity still exists in the Admin, Doctor, or Patient table.
💻 Simple Tech Language:
@Component bean using JJWT 0.12.6 and @Value("${jwt.secret}"). Generates HMAC-SHA256 signed JWTs valid for 7 days, extracts the sub claim via .verifyWith(SecretKey), and verifies user existence per role (admin, doctor, patient).
👔 Interview Language (IVW):
"Implements stateless HMAC-SHA256 JWT lifecycle management. Decouples user identity claims from server session memory while enforcing signature verification and role-bound repository confirmation."
📂 2. AppointmentService.java (Bookings, Updates & Cancellations)

File Location: AppointmentService.java

🔹 Chunk 1: bookAppointment & updateAppointment
java
@Transactional
public int bookAppointment(Appointment appointment) {
    try {
        appointmentRepository.save(appointment);
        return 1;
    } catch (Exception e) {
        return 0;
    }
}
java
Optional<Appointment> existingOpt = appointmentRepository.findById(appointment.getId());
if (!existing.getPatient().getId().equals(appointment.getPatient().getId())) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
}
int validationResult = service.validateAppointment(appointment); // 1=OK, 0=Taken, -1=No Doctor
🛋️ Layman Language:
bookAppointment saves a new booking slip (1 if saved, 0 if failed). When updating a booking (updateAppointment), we first make sure the appointment exists, check that the same patient owns it, and ask service.validateAppointment whether the new slot is actually free before saving!
💻 Simple Tech Language:
Wraps writes in @Transactional. Checks ownership (patient.getId()) and delegates slot availability validation to Service.validateAppointment(), returning 404, 403, 400, 409, or 200 OK.
👔 Interview Language (IVW):
"Enforces transactional atomicity, resource ownership verification, and conflict detection prior to mutating scheduled appointment slots."
🔹 Chunk 2: cancelAppointment, getAppointment & changeStatus
java
if (patient == null || !appointment.getPatient().getId().equals(patient.getId())) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
}
appointmentRepository.delete(appointment);
java
LocalDateTime start = date.atStartOfDay();
LocalDateTime end = date.atTime(LocalTime.MAX);
// Queries either all day appointments OR filtered by patient name, then converts to AppointmentDTO
🛋️ Layman Language:
Nobody can cancel someone else's appointment (cancelAppointment reads the JWT badge first!). For doctors checking their daily roster (getAppointment), we compute midnight-to-midnight for that day, optionally filter by patient name, and return clean AppointmentDTO slips.
💻 Simple Tech Language:
cancelAppointment extracts email via tokenService.extractEmail(token), verifies ownership, and deletes the entity. getAppointment maps LocalDate to day boundaries (00:00–23:59:59), queries MySQL, and converts entities to AppointmentDTO via streams.
👔 Interview Language (IVW):
"Combines JWT subject ownership guards with bounded temporal range queries and DTO projection to expose secure daily appointment feeds."
📂 3. DoctorService.java (Availability, CRUD & 7 Search Filters)

File Location: DoctorService.java

🔹 Chunk 1: Smart Slot Availability (getDoctorAvailability)
java
Set<String> bookedStartTimes = bookedAppointments.stream()
        .map(appt -> appt.getAppointmentTime().toLocalTime().format(timeFormatter))
        .collect(Collectors.toSet());
return allSlots.stream()
        .filter(slot -> !bookedStartTimes.contains(slot.split("-")[0].trim()))
        .collect(Collectors.toList());
🛋️ Layman Language:
Suppose a doctor works 09:00-10:00, 10:00-11:00, and 11:00-12:00. If someone already booked 09:00, this code crosses "09:00-10:00" off the list and returns only the open remaining slots!
💻 Simple Tech Language:
Fetches doctor's availableTimes and booked appointments on date. Collects booked start times (HH:mm) into a Set for 
𝑂
(
1
)
O(1) lookup and filters out matching slots.
👔 Interview Language (IVW):
"Computes dynamic slot availability via set-difference filtering in 
𝑂
(
𝑁
)
O(N) time inside a read-only transaction."
🔹 Chunk 2: Doctor CRUD, Cascade Delete, Login & Time Filters
java
// saveDoctor: -1 if email exists, 1 on save, 0 on error
// deleteDoctor: appointmentRepository.deleteAllByDoctorId(id) THEN doctorRepository.deleteById(id)
// validateDoctor: checks findByEmail + password -> generates JWT token
// filterDoctorByTime: parses hours (< 12 = AM, >= 12 = PM) or AM/PM text cleanly
🛋️ Layman Language:
Prevents duplicate doctor emails (saveDoctor), deletes a doctor's appointments before removing the doctor (deleteDoctor so MySQL never complains about broken links), validates doctor login passwords (validateDoctor), and runs all 7 search combinations (by name, specialty, AM/PM shift, or any combo!). Notice we also force availableTimes.size() inside @Transactional so Hibernate doesn't lose the times after closing the DB connection!
💻 Simple Tech Language:
Implements CRUD status codes (1, -1, 0), transactional cascade deletion, credential verification with TokenService, eager collection initialization (due to spring.jpa.open-in-view=false), and 7 filter query methods under "doctors" map key.
👔 Interview Language (IVW):
"Addresses open-in-view=false lazy-loading constraints via explicit collection initialization within @Transactional(readOnly = true) boundaries while enforcing cascade integrity on deletes."
📂 4. PatientService.java (Patient Profiles & Appointment Filters)

File Location: PatientService.java

🔹 Key Chunks: createPatient, getPatientAppointment, & Filters
java
if (patient == null || !patient.getId().equals(id)) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
}
java
if ("past".equalsIgnoreCase(condition)) status = 1;
else if ("future".equalsIgnoreCase(condition)) status = 0;
🛋️ Layman Language:
Saves new patients (createPatient), grabs a patient's profile from their token (getPatientDetails), ensures Patient A can never peek at Patient B's appointments (getPatientAppointment), and filters bookings by "past" (completed = 1), "future" (upcoming = 0), doctor name, or both — always converting rows into clean AppointmentDTO slips!
💻 Simple Tech Language:
Maps string condition filters ("past"/"future") to status codes (1/0), validates token email against requested id, queries AppointmentRepository, and maps results via convertToDTO().
👔 Interview Language (IVW):
"Prevents Insecure Direct Object Reference (IDOR) vulnerabilities by cross-checking JWT subject identity against requested path id before mapping persistent entities into response DTOs."
📂 5. PrescriptionService.java (MongoDB Prescription Logic)

File Location: PrescriptionService.java

🔹 Key Chunks: Duplicate Guard & Lookup
java
List<Prescription> existing = prescriptionRepository.findByAppointmentId(prescription.getAppointmentId());
if (existing != null && !existing.isEmpty()) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
}
prescriptionRepository.save(prescription);
return ResponseEntity.status(HttpStatus.CREATED).body(response); // 201 Created
🛋️ Layman Language:
Before saving a prescription in MongoDB, checks if the doctor already wrote one for that same appointment (400 Bad Request if duplicate; 201 Created "Prescription saved" if new). getPrescription pulls up the prescription document for an appointment (200 OK).
💻 Simple Tech Language:
Enforces one-prescription-per-appointment business rule using PrescriptionRepository.findByAppointmentId(), returning semantic HTTP status codes (201, 400, 200, 500).
👔 Interview Language (IVW):
"Enforces application-level idempotency constraints on MongoDB document writes and separates NoSQL storage interactions behind consistent ResponseEntity wrappers."
📂 6. Service.java (Central Coordinator & Validation Hub)

File Location: Service.java

🔹 Key Chunks: Auth Validation, Smart Filter Router & Slot Validator
java
@org.springframework.stereotype.Service
public class Service { ... }
🛋️ Layman Language:
Think of Service.java as the Hospital Chief Receptionist:
validateToken: Checks anyone's JWT badge (401 if fake/expired).
validateAdmin / validatePatientLogin: Checks Admin username or Patient email + password and hands out JWT tokens.
validatePatient: Makes sure email and phone aren't already taken (true = new patient ok!).
validateAppointment: Checks doctor ID exists (-1 if missing) and time slot is open (1 = open, 0 = booked).
filterDoctor & filterPatient: Smart traffic directors that pick the exact right filter method depending on which search boxes the user filled out!
💻 Simple Tech Language:
Uses @org.springframework.stereotype.Service FQN to avoid annotation class name collision. Coordinates TokenService, repositories, DoctorService, and PatientService for auth, slot validation, and dynamic multi-criteria routing (handling blank or literal "null" inputs).
👔 Interview Language (IVW):
"Implements the Facade Pattern over multi-domain repositories and services, normalizing nullable query strings (null / empty / literal 'null') and centralizing cross-cutting validation and token verification."
✅ Verification Summary
File	Build Status (mvn compile)	Line-by-Line Simple Comments
TokenService.java	✅ Compiled	✅ Yes + blank line spacing
AppointmentService.java	✅ Compiled	✅ Yes + blank line spacing
DoctorService.java	✅ Compiled	✅ Yes + blank line spacing
PatientService.java	✅ Compiled	✅ Yes + blank line spacing
PrescriptionService.java	✅ Compiled	✅ Yes + blank line spacing
Service.java	✅ Compiled	✅ Yes + blank line spacing
ImplM5.md & basicThryM5.md	✅ Updated	Added Services & JWT architecture notes

Next up: Send the Controllers & Exception Handler section of Chapter 4 whenever you're ready!

---------------------------------------------------------------------
---------------------------------------------------------------------

🔐 TokenService.java — Updated to Match Lab Specification

File Location: TokenService.java

✅ Verification Against Lab Requirements
Requirement	Implementation in TokenService.java	Status
@Component annotation	@Component above class declaration	✅
Injected repositories (private final)	adminRepository, doctorRepository, patientRepository via constructor	✅
getSigningKey()	Converts @Value("${jwt.secret}") into HMAC-SHA SecretKey via Keys.hmacShaKeyFor()	✅
generateToken(String identifier)	Sets subject(identifier), issuedAt(now), 7-day expiration, signed with getSigningKey()	✅
extractIdentifier(String token)	Parses & verifies signature via Jwts.parser().verifyWith(getSigningKey()), returns subject	✅
validateToken(String token, String user)	Calls extractIdentifier(token) & checks admin/doctor/patient DB existence (true/false)	✅
Build Check (mvn compile)	BUILD SUCCESS (28 source files compiled cleanly)	✅

(Note: A delegating extractEmail(String token) alias is also kept so any callers expecting that name work seamlessly too!)

🔹 Detailed Chunk Explanation: extractIdentifier & validateToken
java
    public String extractIdentifier(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
java
    public boolean validateToken(String token, String user) {
        try {
            String identifier = extractIdentifier(token);
            if (identifier == null || identifier.isBlank()) {
                return false;
            }
            if ("admin".equalsIgnoreCase(user)) {
                return adminRepository.findByUsername(identifier) != null;
            } else if ("doctor".equalsIgnoreCase(user)) {
                return doctorRepository.findByEmail(identifier) != null;
            } else if ("patient".equalsIgnoreCase(user)) {
                return patientRepository.findByEmail(identifier) != null;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
🛋️ Layman Language:
extractIdentifier takes a visitor's hospital passkey, verifies the secret hospital seal (getSigningKey), opens the card, and reads the name written inside (either the Admin's username, or the Doctor/Patient's email).
validateToken then walks over to the Admin, Doctor, or Patient filing cabinet (depending on user) and confirms: "Yes, this person actually exists in our hospital, and their passkey hasn't expired!" If anything looks suspicious or expired, catch (Exception e) safely returns false.
💻 Simple Tech Language:
Uses JJWT 0.12.6 builder/parser API (verifyWith, parseSignedClaims, getPayload, getSubject). validateToken extracts the sub claim via extractIdentifier(token), routes lookup by role to the appropriate JPA repository (findByUsername or findByEmail), and catches expired/malformed JWT exceptions to return false.
👔 Interview Language (IVW):
"Enforces cryptographic JWT signature verification and active principal lookup against relational persistence, mitigating tampered, expired, or revoked-user token replay without maintaining server-side session state."

Send the Controllers & Global Exception Handler section whenever you're ready to wrap up Chapter 4!


---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
CONTROLLER
---------------------------------------------------------------------

Module 5 — Unit 1: REST Endpoints with Spring Boot
🏥 Chapter 4: Creating All 5 REST Controllers + ValidationFailed

All 5 REST controllers and ValidationFailed.java are now implemented with 1–2 lines of simple layman comments above every single line, blank line spacing, and verified with mvn compile (BUILD SUCCESS across all 28 source files).

📂 1. AdminController.java (Admin Login Door)

File Location: AdminController.java

java
@RestController
@RequestMapping("${api.path}" + "admin")
public class AdminController {
    private final Service service;
    public AdminController(Service service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<Map<String, String>> adminLogin(@RequestBody Admin admin) {
        return service.validateAdmin(admin);
    }
}
🛋️ Layman Language:
Imagine the Admin reception window (/admin). When an Admin walks up and hands over their username and password via a POST request, the clerk (AdminController) passes it directly to service.validateAdmin(admin) and hands back either a security badge (JWT token) or an error note.
💻 Simple Tech Language:
@RestController exposes JSON endpoints at ${api.path}admin (/admin). Constructor injection brings in Service. @PostMapping deserializes the incoming JSON into an Admin object via @RequestBody and returns the ResponseEntity<Map<String, String>> from validateAdmin.
👔 Interview Language (IVW):
"Exposes a stateless POST authentication endpoint decoupled from business validation logic through constructor-injected service delegation."
📂 2. AppointmentController.java (Bookings, Updates & Cancellations)

File Location: AppointmentController.java

🔹 Chunk 1: Fetching Daily Doctor Appointments (GET)
java
@GetMapping("/{date}/{patientName}/{token}")
public ResponseEntity<Map<String, Object>> getAppointments(@PathVariable LocalDate date,
                                                           @PathVariable String patientName,
                                                           @PathVariable String token) {
    ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");
    if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
        return ResponseEntity.status(tokenCheck.getStatusCode()).body(new HashMap<>(tokenCheck.getBody()));
    }
    return ResponseEntity.status(HttpStatus.OK).body(appointmentService.getAppointment(patientName, date, token));
}
🛋️ Layman Language:
When a doctor opens their schedule for a specific calendar date, this door checks their doctor security badge ("doctor" role) first. If valid, it fetches all appointments for that day (filtered by patient name if provided).
💻 Simple Tech Language:
Maps HTTP GET /appointments/{date}/{patientName}/{token}. Spring converts {date} into LocalDate. Validates "doctor" JWT token first, returning 401 on failure or 200 OK with the appointments map.
👔 Interview Language (IVW):
"Enforces role-scoped endpoint access (doctor) via pre-execution token verification before delegating temporal range queries."
🔹 Chunk 2: Booking (POST), Updating (PUT) & Cancelling (DELETE)
java
@PostMapping("/{token}") // Validates "patient" token -> validates slot (-1 missing doc, 0 busy) -> 201 Created
@PutMapping("/{token}")  // Validates "patient" token -> delegates update to appointmentService.updateAppointment
@DeleteMapping("/{id}/{token}") // Validates "patient" token -> delegates delete to appointmentService.cancelAppointment
🛋️ Layman Language:
Three patient actions, all requiring a valid "patient" badge first:
POST (Book): Checks @Valid rules, verifies the doctor exists (-1 = 404) and slot is free (0 = 409 Conflict), then books (201 Created).
PUT (Reschedule): Checks @Valid rules and asks AppointmentService to move the slot cleanly.
DELETE (Cancel): Cancels the booking by ID if the token owner actually booked it.
💻 Simple Tech Language:
Uses @Valid @RequestBody Appointment to trigger bean validation (@NotNull, @Future) prior to execution. Enforces "patient" JWT validation and maps business return codes (-1, 0, 1) to proper HTTP codes (404, 409, 201, 500).
👔 Interview Language (IVW):
"Implements full RESTful CRUD over /appointments with declarative JSR-380 payload validation, optimistic slot conflict detection (409 Conflict), and semantic HTTP response mapping."
📂 3. DoctorController.java (Doctor Management, Login & Search)

File Location: DoctorController.java

🔹 All 7 Endpoints at a Glance
java
@GetMapping("/availability/{user}/{doctorId}/{date}/{token}") // Token checked for `user`, returns open slots
@GetMapping                                                   // Public directory: returns {"doctors": [...]}
@PostMapping("/{token}")                                      // Admin-only: saves doctor (201 / 409 / 500)
@PostMapping("/login")                                        // Doctor login: validates credentials & returns JWT
@PutMapping("/{token}")                                       // Admin-only: updates doctor (200 / 404 / 500)
@DeleteMapping("/{id}/{token}")                               // Admin-only: deletes doctor + appts (200 / 404)
@GetMapping("/filter/{name}/{time}/{speciality}")             // Public smart search across name, shift, specialty
🛋️ Layman Language:
The Doctor Control Desk handles everything about doctors:
Open Slots: Any logged-in user can check which 1-hour slots a doctor still has open on a date.
All Doctors / Filter Search: Patients and Admins can list all doctors or search by name, AM/PM shift, and specialty.
Admin Actions (POST, PUT, DELETE): Only someone carrying a valid Admin badge can hire a new doctor, update doctor details, or delete a doctor!
Doctor Login: Lets doctors log in with email + password to receive their JWT badge.
💻 Simple Tech Language:
Mapped at ${api.path}doctor. Protects mutating endpoints (POST, PUT, DELETE) with service.validateToken(token, "admin"), delegates login to doctorService.validateDoctor(login), and delegates multi-parameter filtering to service.filterDoctor(...).
👔 Interview Language (IVW):
"Segregates public directory queries from privileged administrative mutations via explicit RBAC token enforcement, mapping service status integers (1, -1, 0) to RESTful HTTP codes (201/200, 409/404, 500)."
📂 4. PatientController.java (Signup, Login & Patient History)

File Location: PatientController.java

🔹 All 5 Endpoints at a Glance
java
@GetMapping("/{token}")                                 // Reads profile details using patient JWT token
@PostMapping                                            // Signup: checks validatePatient() uniqueness -> 201 / 409
@PostMapping("/login")                                  // Login: validates email + password -> returns JWT
@GetMapping("/{id}/{token}")                            // Fetches appointments for patient ID (IDOR checked!)
@GetMapping("/filter/{condition}/{name}/{token}")       // Filters history by "past"/"future" & doctor name
🛋️ Layman Language:
The Patient Help Desk handles:
Signup (POST /patient): Checks that email/phone aren't already taken (409 Conflict if duplicate, 201 Created "Signup successful" if new).
Login (POST /patient/login): Checks email & password and gives a JWT badge.
My Details & History (GET): Validates the patient's badge first before showing their profile or filtering past/future appointments.
💻 Simple Tech Language:
Mapped at /patient. Uses @Valid @RequestBody Patient on signup and service.validatePatient(patient) for uniqueness checks. Protects profile, appointments, and filter routes using service.validateToken(token, "patient").
👔 Interview Language (IVW):
"Enforces pre-persistence uniqueness checks (409 Conflict) on patient onboarding and protects private medical schedules behind JWT subject verification."
📂 5. PrescriptionController.java (MongoDB Prescriptions)

File Location: PrescriptionController.java

🔹 Saving Prescription & Auto-Updating Appointment Status
java
@PostMapping("/{token}")
public ResponseEntity<Map<String, String>> savePrescription(@Valid @RequestBody Prescription prescription,
                                                            @PathVariable String token) {
    ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");
    if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
        return tokenCheck;
    }
    ResponseEntity<Map<String, String>> saveResponse = prescriptionService.savePrescription(prescription);
    if (saveResponse.getStatusCode().is2xxSuccessful() && prescription.getAppointmentId() != null) {
        appointmentService.changeStatus(1, prescription.getAppointmentId());
    }
    return saveResponse;
}
🛋️ Layman Language:
Only a logged-in Doctor can write or view prescriptions! Notice a super smart touch here: as soon as the doctor saves a prescription into MongoDB, the controller automatically flips that appointment's status in MySQL to 1 (Completed) — bridging both databases seamlessly!
💻 Simple Tech Language:
Mapped at ${api.path}prescription. Validates "doctor" JWT token on both POST and GET endpoints. On successful MongoDB prescription persistence (201 Created), invokes appointmentService.changeStatus(1, appointmentId) to update MySQL status atomically.
👔 Interview Language (IVW):
"Orchestrates cross-store workflow consistency between MongoDB (PrescriptionService) and MySQL (AppointmentService), gating status mutation on confirmed prescription persistence."
📂 6. ValidationFailed.java (Global Validation Safety Net)

File Location: ValidationFailed.java

java
@RestControllerAdvice
public class ValidationFailed {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            String errorMessage = error.getDefaultMessage();
            errors.put("message", "" + errorMessage);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}
🛋️ Layman Language:
Think of @RestControllerAdvice as a hospital safety net stretched under every single controller! Whenever someone sends bad input (like an invalid email "abc", a 5-digit phone number, or a past appointment date), @Valid blows the whistle and throws MethodArgumentNotValidException. Instead of crashing with ugly Java error walls, ValidationFailed catches it and replies politely with HTTP 400 Bad Request and { "message": "Phone number must be exactly 10 digits" }.
💻 Simple Tech Language:
Annotated with @RestControllerAdvice (@ControllerAdvice + @ResponseBody). @ExceptionHandler(MethodArgumentNotValidException.class) intercepts JSR-380 validation exceptions across all controllers, loops through FieldError entries, extracts defaultMessage, and returns ResponseEntity with 400 BAD_REQUEST.
👔 Interview Language (IVW):
"Centralizes cross-cutting Bean Validation exception handling via Spring's @RestControllerAdvice AOP interceptor, guaranteeing uniform 400 Bad Request error schemas across the entire API surface."
✅ Verification & Documentation Check
File	Build (mvn compile)	Comments & Spacing
AdminController.java	✅ Compiled	✅ Line-by-line simple comments + spacing
AppointmentController.java	✅ Compiled	✅ Line-by-line simple comments + spacing
DoctorController.java	✅ Compiled	✅ Line-by-line simple comments + spacing
PatientController.java	✅ Compiled	✅ Line-by-line simple comments + spacing
PrescriptionController.java	✅ Compiled	✅ Line-by-line simple comments + spacing
ValidationFailed.java	✅ Compiled	✅ Line-by-line simple comments + spacing
ImplM5.md & basicThryM5.md	✅ Updated	Added Controllers & @RestControllerAdvice docs

(Notice: We also spotted DashboardController.java in mvc/ is still a skeleton — let me know if you want that implemented too, or send the next part of Module 5 such as Testing/Dockerization!)


---------------------------------------------------------------------
---------------------------------------------------------------------

# 3- CH3- UNIT 2 - M5

I have created Dockerfile and .dockerignore inside back-end/ (with simple layman comments above every line), and updated ImplM5.md and basicThryM5.md.

(Note: I checked docker --version on your PC — Docker Desktop isn't installed yet, so once you install Docker after watching the Apna College Docker video, all the commands below will work right away!)

🐳 Docker Steps Explained Simply (Module 5 — Unit 2)
🌟 First: What is Docker? (Image vs. Container)
🛋️ Layman Language: Think of a Tiffin Box (Lunchbox) that packs your whole meal, spoon, and napkin together so it tastes identical whether you open it at home, in an office, or on a train.
Dockerfile: The written recipe card saying how to pack the box.
Docker Image: The packed sealed lunchbox created from that recipe.
Docker Container: When you actually open and eat/run that lunchbox on a computer.
💻 Simple Technical Language: Docker packages your Spring Boot code, Java version, and libraries into one portable Image. When you run that image, it starts a Container — an isolated mini-environment that runs identically on Windows, Mac, Linux, or cloud servers.
👔 Interview (IVW) Simple Language: "Docker solves the 'it works on my machine' problem by packaging the app and its runtime (Java tools needed to run it) into a lightweight, portable container (an isolated running box) that behaves the exact same way everywhere."
📦 Step 1: Multi-Stage Dockerfile Line-by-Line

Why 2 Stages (Multi-Stage Build)?

🛋️ Layman: Imagine building a dining table. You need a big noisy workshop with saws, glue, and wood scraps (Stage 1). Once the table (app.jar) is finished, you leave the saws and sawdust behind and carry only the finished table into your clean dining room (Stage 2).
🔹 Stage 1: The Builder Workshop (Compile Code into .jar)
dockerfile
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests
🛋️ Layman Language:
FROM maven... AS builder: Rent a temporary workshop named "builder" that already has Maven and Java 17.
WORKDIR /app: Walk into a clean folder called /app inside that workshop.
COPY pom.xml . & COPY src ./src: Bring in our shopping list (pom.xml) and our Java/HTML code (src).
RUN mvn clean package -DskipTests: Build the whole project and pack it into one runnable file (back-end-0.0.1-SNAPSHOT.jar), skipping tests for speed.
💻 Simple Technical Language: Uses a JDK + Maven base image aliased as builder. Copies pom.xml before src/ (so Docker caches downloaded dependencies cleanly on rebuilds) and compiles the packaged Spring Boot .jar inside /app/target/.
👔 Interview (IVW) Simple Language: "Stage 1 compiles and packages (bundles) the Spring Boot project into an executable .jar file using a Maven + JDK image, while copying pom.xml first to cache (save for reuse) Maven libraries across builds."
🔹 Stage 2: The Clean Dining Room (Only Run the .jar)
dockerfile
FROM eclipse-temurin:17.0.15_6-jre
WORKDIR /app
COPY --from=builder /app/target/back-end-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
🛋️ Layman Language:
FROM eclipse-temurin:...-jre: Throw away the noisy workshop and open a tiny, lightweight room that has only Java Runner (JRE) (no Maven, no source code!).
COPY --from=builder ... app.jar: Carry ONLY the finished .jar file from Stage 1 into this tiny room and name it app.jar.
EXPOSE 8080: Put a sign on the door saying "Visitors come in through port 8080."
ENTRYPOINT ["java", "-jar", "app.jar"]: As soon as the box turns on, automatically run java -jar app.jar.
💻 Simple Technical Language: Switches to a smaller JRE-only base image, copies only the built .jar artifact from the builder stage, documents port 8080, and sets the startup command. This dramatically shrinks final image size and removes unused build tools.
👔 Interview (IVW) Simple Language: "Stage 2 uses a lightweight JRE-only image (only runs Java, cannot compile code) and copies just the built app.jar from Stage 1, cutting image size and reducing attack surface (fewer unused tools for hackers to exploit)."
🛠️ Step 2 & Step 3: Build, Run & Open in Browser

Run inside back-end/ (where Dockerfile lives):

powershell
# 1. Build the Docker Image from Dockerfile (the "." means current folder)
docker build -t smart-clinic-backend .
# 2. Start a running Container from that Image
docker run -d -p 8080:8080 --name smart-clinic smart-clinic-backend
🛋️ Layman Language:
docker build -t smart-clinic-backend .: Reads your Dockerfile recipe in the current folder (.) and bakes a ready-to-run image box named smart-clinic-backend.
docker run: Starts the container:
-d: Runs quietly in the background (doesn't lock your terminal).
-p 8080:8080: Connects your laptop's port 8080 (host) ➡️ container's port 8080. That is why opening http://localhost:8080 in Chrome shows the app!
--name smart-clinic: Gives this running container an easy nickname (smart-clinic).
💻 Simple Technical Language: docker build -t tags and creates the image from the local build context. docker run -d -p 8080:8080 launches it in detached (background) mode with port forwarding from host 8080 to container 8080.
👔 Interview (IVW) Simple Language: "docker build creates a layered image from the Dockerfile, and docker run -d -p 8080:8080 starts an isolated container in detached mode (background) mapping host traffic on port 8080 straight into the container."

💡 Important Real-World Tip when Running Locally with Docker:
Inside a Docker container, localhost means inside the container itself — NOT your Windows laptop where MySQL (3306) and MongoDB (27017) live! When running locally on Windows/Mac Docker Desktop, you point the container to your laptop using host.docker.internal via -e environment flags:

powershell
docker run -d -p 8080:8080 --name smart-clinic `
  -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/cms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" `
  -e SPRING_DATA_MONGODB_URI="mongodb://root:db1234@host.docker.internal:27017/prescriptions?authSource=admin" `
  smart-clinic-backend
☁️ Step 4: Push to Docker Hub (Cloud Storage for Images)
powershell
# 1. Put your Docker Hub username label on the image
docker tag smart-clinic-backend your-docker-username/smart-clinic-backend:latest
# 2. Sign in to your Docker Hub account
docker login
# 3. Upload the image to Docker Hub
docker push your-docker-username/smart-clinic-backend:latest
🛋️ Layman Language: Just like GitHub stores your code online so you or a server can download it anytime, Docker Hub stores your packed Docker Images online! First you put your username sticker on the box (tag), log in (login), and upload it (push).
💻 Simple Technical Language: Tags the local image with <username>/<repo>:<tag> format required by Docker Hub, authenticates via CLI, and uploads image layers so CI/CD servers or cloud hosts can docker pull and deploy it.
👔 Interview (IVW) Simple Language: "Pushing tagged images to a container registry (like Docker Hub) decouples build servers from deployment servers, allowing CI/CD pipelines (automated test-and-deploy workflows) to deploy the exact tested artifact."
🛡️ Step 5: Docker Best Practices (Quick Summary)
Smaller Images: Use multi-stage builds and slim/JRE images instead of full JDKs.
.dockerignore: Skip heavy/unnecessary folders (target/, .git/, docs_bknd/) so Docker doesn't waste time copying them (just like .gitignore!).
Security: Don't pass hardcoded passwords inside Dockerfile; inject DB URLs/secrets at runtime via environment variables (-e), avoid root user in production, and pin exact version tags (like 17.0.15_6-jre instead of latest).

Ready whenever you want to paste the final CI (Continuous Integration) unit of Module 5!


---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------
# DOCKER INSTRUCTIONS

PS 
- wsl --status
F:\7-proj\smart_clinic_proj_coursera\smart_clinic_baseCode_proj\java-database-capstone\back-end> wsl --status
Default Distribution: Ubuntu
Default Version: 2
WSL1 is not supported with your current machine configuration.
Please enable the "Windows Subsystem for Linux" optional component to use WSL1.
PS 

- docker --version
F:\7-proj\smart_clinic_proj_coursera\smart_clinic_baseCode_proj\java-database-capstone\back-end> docker --version
Docker version 29.10.1, build c48360f
PS 

- 
F:\7-proj\smart_clinic_proj_coursera\smart_clinic_baseCode_proj\java-database-capstone\back-end> docker run hello-world

Hello from Docker!
This message shows that your installation appears to be working correctly.

To generate this message, Docker took the following steps:
 1. The Docker client contacted the Docker daemon.
 2. The Docker daemon pulled the "hello-world" image from the Docker Hub.
    (amd64)
 3. The Docker daemon created a new container from that image which runs the
    executable that produces the output you are currently reading.
 4. The Docker daemon streamed that output to the Docker client, which sent it
    to your terminal.

To try something more ambitious, you can run an Ubuntu container with:
 $ docker run -it ubuntu bash


- docker build -t smart-clinic-backend .
 F:\7-proj\smart_clinic_proj_coursera\smart_clinic_baseCode_proj\java-database-capstone\back-end> docker build -t smart-clinic-backend .
 ```
[+] Building 310.6s (16/16) FINISHED                                                      docker:desktop-linux
 => [internal] load build definition from Dockerfile                                                      0.1s
 => => transferring dockerfile: 1.67kB                                                                    0.0s
 => [internal] load metadata for docker.io/library/eclipse-temurin:17.0.15_6-jre                          5.1s
 => [internal] load metadata for docker.io/library/maven:3.9.9-eclipse-temurin-17                         4.6s
 => [auth] library/maven:pull token for registry-1.docker.io                                              0.0s
 => [auth] library/eclipse-temurin:pull token for registry-1.docker.io                                    0.0s
 => [internal] load .dockerignore                                                                         0.1s
 => => transferring context: 317B                                                                         0.0s
 => [builder 1/5] FROM docker.io/library/maven:3.9.9-eclipse-temurin-17@sha256:f58d59b6273e785ac0a4477  206.1s
 => => resolve docker.io/library/maven:3.9.9-eclipse-temurin-17@sha256:f58d59b6273e785ac0a4477f6e9b5ba1d  0.0s
 => => sha256:955067be877db9298a5676257b42553507c2cf1129b9e626033e2d48c33577e7 155B / 155B                0.5s
 => => sha256:2d56ad71dc3b91726c3f2ceaa3a5917bddafd133435af8f5b444a4f3e690492b 359B / 359B                0.8s
 => => sha256:3fa0bcda0f1da02f4ec2a7978b9d08b534ab12742726582ba3908e70f0329ffc 848B / 848B                0.8s
 => => sha256:e778c13590fd085adef1b77b7188d40026e1c681d1b51f982519a3cc79faa4c5 9.17MB / 9.17MB           51.8s
 => => sha256:ddcf5fb2d06ceba3ca7015c4e844c4ff884ef85f4b22be6bde29e1c3a9b5be67 22.54MB / 22.54MB         44.8s
 => => sha256:d9815e77b54f33dbcd213d596eeaad209e5255afa9c22666ba991c8c1daf1211 2.28kB / 2.28kB            0.9s
 => => sha256:c70eff9bffbbfe89f4317fcbc629c8b55f368a6376f739f347d783caf8d2fe79 160B / 160B                0.9s
 => => sha256:b61b7669ae30b45ca88696ba9b505614969b7b22fcfbc0131aafe11a21cf6028 144.65MB / 144.65MB      140.1s
 => => sha256:7bbafedfaf521e89144400b08c3dbacde18a658508d1b700f2b98bf123959ebe 22.95MB / 22.95MB         46.6s
 => => sha256:d9d352c11bbd3880007953ed6eec1cbace76898828f3434984a0ca60672fdf5a 29.72MB / 29.72MB         47.4s
 => => extracting sha256:d9d352c11bbd3880007953ed6eec1cbace76898828f3434984a0ca60672fdf5a                 0.6s
 => => extracting sha256:7bbafedfaf521e89144400b08c3dbacde18a658508d1b700f2b98bf123959ebe                 0.4s
 => => extracting sha256:b61b7669ae30b45ca88696ba9b505614969b7b22fcfbc0131aafe11a21cf6028                 1.1s
 => => extracting sha256:c70eff9bffbbfe89f4317fcbc629c8b55f368a6376f739f347d783caf8d2fe79                 0.0s
 => => extracting sha256:d9815e77b54f33dbcd213d596eeaad209e5255afa9c22666ba991c8c1daf1211                 0.0s
 => => extracting sha256:ddcf5fb2d06ceba3ca7015c4e844c4ff884ef85f4b22be6bde29e1c3a9b5be67                 0.4s
 => => extracting sha256:e778c13590fd085adef1b77b7188d40026e1c681d1b51f982519a3cc79faa4c5                 0.1s
 => => extracting sha256:3fa0bcda0f1da02f4ec2a7978b9d08b534ab12742726582ba3908e70f0329ffc                 0.0s
 => => extracting sha256:2d56ad71dc3b91726c3f2ceaa3a5917bddafd133435af8f5b444a4f3e690492b                 0.0s
 => => extracting sha256:955067be877db9298a5676257b42553507c2cf1129b9e626033e2d48c33577e7                 0.0s
 => [stage-1 1/3] FROM docker.io/library/eclipse-temurin:17.0.15_6-jre@sha256:e46d19ca8758322d37a4f2615  94.9s
 => => resolve docker.io/library/eclipse-temurin:17.0.15_6-jre@sha256:e46d19ca8758322d37a4f26150d63e5038  0.0s
 => => sha256:0fa986081a98865ee740d0e059a5c3e2226804269576e5087e690173f10b1dcd 2.28kB / 2.28kB            1.2s
 => => sha256:07b3f1f920d062c338f6a28468ea0cf04faab335ed2b6d0c67f9e5fd042be949 159B / 159B                1.5s
 => => sha256:68c52590ddd5fdcff72264b5e9edf6a265e9da8d5c3e23f038811cecff5026ea 46.96MB / 46.96MB         93.9s
 => => sha256:55035e41390b85f5bd39b045277f50a1f5060b62ecafbe415dabcc696667c786 16.97MB / 16.97MB         62.0s
 => => sha256:32f112e3802cadcab3543160f4d2aa607b3cc1c62140d57b4f5441384f40e927 29.72MB / 29.72MB         81.0s
 => => extracting sha256:32f112e3802cadcab3543160f4d2aa607b3cc1c62140d57b4f5441384f40e927                 0.6s
 => => extracting sha256:55035e41390b85f5bd39b045277f50a1f5060b62ecafbe415dabcc696667c786                 0.4s
 => => extracting sha256:68c52590ddd5fdcff72264b5e9edf6a265e9da8d5c3e23f038811cecff5026ea                 0.7s
 => => extracting sha256:07b3f1f920d062c338f6a28468ea0cf04faab335ed2b6d0c67f9e5fd042be949                 0.0s
 => => extracting sha256:0fa986081a98865ee740d0e059a5c3e2226804269576e5087e690173f10b1dcd                 0.0s
 => [internal] load build context                                                                         0.2s
 => => transferring context: 790.94kB                                                                     0.1s
 => [stage-1 2/3] WORKDIR /app                                                                            0.4s
 => [builder 2/5] WORKDIR /app                                                                            0.2s
 => [builder 3/5] COPY pom.xml .                                                                          0.0s
 => [builder 4/5] COPY src ./src                                                                          0.0s
 => [builder 5/5] RUN mvn clean package -DskipTests                                                      96.9s
 => [stage-1 3/3] COPY --from=builder /app/target/back-end-0.0.1-SNAPSHOT.jar app.jar                     0.1s
 => exporting to image                                                                                    1.7s
 => => exporting layers                                                                                   1.3s
 => => exporting manifest sha256:fac9c26bac9932dfba8fe4f881791dc5a6e72d3b325cebf4bd0710b8c8a1b40c         0.0s
 => => exporting config sha256:b5784eccfbc95d256aab7502bf688a6304541265654d62104b9f0164002ce5b9           0.0s
 => => exporting attestation manifest sha256:37b2f2a350042e462b5f68594e1c2d3445aaa75b363094854c150db6dfe  0.0s
 => => exporting manifest list sha256:cc424c8ab46f6f3b184170a75ee4dc4a35798e5cbcbccdb28d31a79415e5bfc5    0.0s
 => => naming to docker.io/library/smart-clinic-backend:latest                                            0.0s
 => => unpacking to docker.io/library/smart-clinic-backend:latest                                         0.3s
```









---------------------------------------------------------------------
---------------------------------------------------------------------

Here is the easiest step-by-step way to install Docker on Windows, verify it, and check your Smart Clinic app running inside Docker:

## 🛠️ Step 1: Check WSL 2 (Needed by Docker on Windows)

Open PowerShell as Administrator (Win + X → Terminal Admin) and run:
powershell
- wsl --status

If it says WSL 2 is installed → move straight to Step 2.
If it says WSL is not installed → run this single command and restart your PC:
powershell
- wsl --install

## 📦 Step 2: Install Docker Desktop for Windows

Choose either Method A (fastest) or Method B:

Method A — One-line install in PowerShell:
powershell
- winget install Docker.DockerDesktop

Method B — Website download:
Download Docker Desktop for Windows (AMD64) from: https://www.docker.com/products/docker-desktop/

Double-click the installer (keep "Use WSL 2 instead of Hyper-V" checked).
Restart your PC if asked, then open Docker Desktop from the Start Menu and wait ~30 seconds until the bottom-left whale icon turns green (Engine running).

## ✅ Step 3: Verify Docker Is Installed & Working

Open a new VS Code Terminal (PowerShell) and run:
powershell
- docker --version

- docker run hello-world

Expected output:
Docker version 27.x.x...
"Hello from Docker! This message shows that your installation appears to be working correctly."


## 🐳 Step 4: Build & Run Smart Clinic Inside Docker

⚠️ Important: First stop any normal mvn spring-boot:run running on port 8080 (Ctrl + C in terminal) so port 8080 is free for Docker!

Run these commands inside your back-end folder:
powershell

### 1. Go to the folder where Dockerfile & pom.xml live
cd F:\7-proj\smart_clinic_proj_coursera\smart_clinic_baseCode_proj\java-database-capstone\back-end

### 2. Build the Docker Image (takes ~1-2 min the first time)
- docker build -t smart-clinic-backend .

### 3. Run the Docker Container pointing to your Windows laptop's MySQL & MongoDB
```
docker run -d -p 8080:8080 --name smart-clinic `
  -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/cms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" `
  -e SPRING_DATA_MONGODB_URI="mongodb://root:db1234@host.docker.internal:27017/prescriptions?authSource=admin" `
  smart-clinic-backend
```

💡 One-Time MySQL Permission Note (Found on Your System):
Right now your local MySQL root user only allows localhost (not Docker container IP addresses). If docker logs smart-clinic shows Access denied for user 'root'@'...', run this once in MySQL to allow Docker to connect:

powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p1234 -e "CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY '1234'; GRANT ALL PRIVILEGES ON *.* TO 'root'@'%' WITH GRANT OPTION; FLUSH PRIVILEGES;"



## 🔍 Step 5: Check the Output of Docker (CLI + Browser)

Check running containers in Terminal:
powershell
- docker ps

You will see smart-clinic listed with status Up ... and 0.0.0.0:8080->8080/tcp.

Watch the live Spring Boot console logs inside Docker:
powershell
- docker logs -f smart-clinic

Wait until you see: Started BackEndApplication in X.XXX seconds (press Ctrl + C to exit watching logs — container stays running!).

Check in Browser:
UI Home Page: 
- http://localhost:8080
Health API: http://localhost:8080/actuator/health ({"status":"UP"})


### Useful Daily Commands to Stop / Remove Later:
powershell
- docker stop smart-clinic      # Pause/stop the container
- docker start smart-clinic     # Start it again anytime
- docker rm -f smart-clinic     # Delete the container completely


---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------




---------------------------------------------------------------------
---------------------------------------------------------------------



