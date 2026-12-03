# Module 5 — REST Endpoints with Spring Boot & Dockerization

## 📋 Unit 1: REST Endpoints with Spring Boot
### Chapters 1–4: Overview, Spring Boot Backend Recap, & Creating DTOs

---

## 🎯 1. Learning Objectives & Core Architecture (Ch 1–3)
Module 5 connects our database layer (Module 3) and frontend dashboards (Module 4) using a layered **Spring Boot REST API** architecture:

```mermaid
flowchart LR
    Frontend[Frontend JS Services] -->|HTTP JSON + JWT| Controller[Controller Layer: @RestController]
    Controller -->|@Valid DTO| Service[Service Layer: @Service]
    Service -->|JPA Entities / Queries| Repo[Repository Layer: @Repository]
    Repo -->|SQL / NoSQL| DB[(MySQL + MongoDB)]
```

### Key Architectural Layers:
1. **DTO Layer (`DTO/`):** Plain Java objects (`AppointmentDTO`, `Login`) used to safely transfer structured data between client and server without exposing internal database tables.
2. **Controller Layer (`controllers/`):** Handles HTTP requests (`@RestController`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`), triggers validation (`@Valid`), and delegates work to services.
3. **Service Layer (`services/`):** Encapsulates business logic, JWT authentication/token generation (`TokenService`), appointment validation, and mapping between Entities and DTOs.
4. **Repository Layer (`repo/`):** Interfaces extending `JpaRepository` (MySQL) and `MongoRepository` (MongoDB) for database CRUD operations.
5. **Global Exception Handling (`@RestControllerAdvice`):** Intercepts validation failures and exceptions cleanly to return structured HTTP responses (`400`, `401`, `404`, `500`).

---

## 📁 2. Implemented Files (Chapter 4 — Step 1: DTOs)

| File | Path | Purpose | Status |
| :--- | :--- | :--- | :---: |
| **`AppointmentDTO.java`** | `back-end/src/main/java/com/project/app/DTO/AppointmentDTO.java` | Transfers flat appointment, doctor, and patient details with derived date, time, and 1-hour `endTime` | ✅ Implemented & Compiled |
| **`Login.java`** | `back-end/src/main/java/com/project/app/DTO/Login.java` | Captures authentication `identifier` (email or username) and `password` from login requests | ✅ Implemented & Compiled |

---

## 📖 3. Line-by-Line Breakdown (Chapter 4 DTOs)

### 📄 1. `AppointmentDTO.java`
* **Package & Imports:** Placed in `com.project.back_end.DTO`. Imports `LocalDate`, `LocalDateTime`, and `LocalTime` from `java.time`.
* **10 Core Fields:** `id`, `doctorId`, `doctorName`, `patientId`, `patientName`, `patientEmail`, `patientPhone`, `patientAddress`, `appointmentTime`, `status`.
* **3 Derived Fields (Computed automatically inside the constructor):**
  * `appointmentDate` = `appointmentTime.toLocalDate()`
  * `appointmentTimeOnly` = `appointmentTime.toLocalTime()`
  * `endTime` = `appointmentTime.plusHours(1)`
* **Getters:** Standard public getters for all 13 fields to support automatic Jackson JSON serialization. No `@Entity` or `@Id` persistence annotations.

### 📄 2. `Login.java`
* **Package:** `com.project.back_end.DTO`.
* **Fields:**
  * `identifier` (`String`): User's login ID (email for Doctor/Patient, username for Admin).
  * `password` (`String`): User's plaintext password for credential verification.
* **Getters & Setters:** Standard `getIdentifier()`, `setIdentifier()`, `getPassword()`, `setPassword()` for Jackson JSON deserialization from `@RequestBody`.

---

## ✅ 4. Build Verification
* Ran `mvn compile` inside `back-end/`: **BUILD SUCCESS** (28 source files compiled cleanly with Java 17).

---

## 📋 Unit 1: REST Endpoints with Spring Boot
### Chapter 4 — Step 2: Creating Repositories (MySQL JPA & MongoDB)

| Repository Interface | Database | Base Interface | Custom Methods | Status |
| :--- | :--- | :--- | :--- | :---: |
| **`AdminRepository.java`** | MySQL | `JpaRepository<Admin, Long>` | `findByUsername(String username)` | ✅ Compiled |
| **`AppointmentRepository.java`** | MySQL | `JpaRepository<Appointment, Long>` | `findByDoctorIdAndAppointmentTimeBetween`, `findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween`, `deleteAllByDoctorId`, `findByPatientId`, `findByPatient_IdAndStatusOrderByAppointmentTimeAsc`, `filterByDoctorNameAndPatientId`, `filterByDoctorNameAndPatientIdAndStatus`, `updateStatus` | ✅ Compiled |
| **`DoctorRepository.java`** | MySQL | `JpaRepository<Doctor, Long>` | `findByEmail`, `findByNameLike`, `findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase`, `findBySpecialtyIgnoreCase` | ✅ Compiled |
| **`PatientRepository.java`** | MySQL | `JpaRepository<Patient, Long>` | `findByEmail`, `findByEmailOrPhone` | ✅ Compiled |
| **`PrescriptionRepository.java`** | MongoDB | `MongoRepository<Prescription, String>` | `findByAppointmentId(Long appointmentId)` | ✅ Compiled |

---

## 📋 Unit 1: REST Endpoints with Spring Boot
### Chapter 4 — Step 3: Creating Services Layer

| Service Class | Primary Role | Key Methods | Status |
| :--- | :--- | :--- | :---: |
| **`TokenService.java`** | JWT token creation, parsing, and role verification (`@Component`) | `getSigningKey`, `generateToken`, `extractIdentifier`, `validateToken` | ✅ Compiled |
| **`AppointmentService.java`** | Appointment booking, update, cancel, status change, and doctor daily lookup | `bookAppointment`, `updateAppointment`, `cancelAppointment`, `getAppointment`, `changeStatus` | ✅ Compiled |
| **`DoctorService.java`** | Doctor CRUD, availability calculation, login validation, and 7 filter combinations | `getDoctorAvailability`, `saveDoctor`, `updateDoctor`, `getDoctors`, `deleteDoctor`, `validateDoctor`, `filter...` | ✅ Compiled |
| **`PatientService.java`** | Patient creation, profile lookup, and appointment filtering (`past`/`future`/doctor) | `createPatient`, `getPatientAppointment`, `filterByCondition`, `filterByDoctor`, `filterByDoctorAndCondition`, `getPatientDetails` | ✅ Compiled |
| **`PrescriptionService.java`** | MongoDB prescription creation and lookup by appointment ID | `savePrescription`, `getPrescription` | ✅ Compiled |
| **`Service.java`** | Central coordinator: token validation, admin/patient login, appointment slot check, smart filter dispatch | `validateToken`, `validateAdmin`, `filterDoctor`, `validateAppointment`, `validatePatient`, `validatePatientLogin`, `filterPatient` | ✅ Compiled |

---

## 📋 Unit 1: REST Endpoints with Spring Boot
### Chapter 4 — Step 4: Creating Controllers & Global Validation Handler

| File | Base Route | Endpoints & HTTP Methods | Status |
| :--- | :--- | :--- | :---: |
| **`AdminController.java`** | `${api.path}admin` | `POST /admin` (`adminLogin`) | ✅ Compiled |
| **`AppointmentController.java`** | `/appointments` | `GET /{date}/{patientName}/{token}`, `POST /{token}`, `PUT /{token}`, `DELETE /{id}/{token}` | ✅ Compiled |
| **`DoctorController.java`** | `${api.path}doctor` | `GET /availability/{user}/{doctorId}/{date}/{token}`, `GET /doctor`, `POST /{token}`, `POST /login`, `PUT /{token}`, `DELETE /{id}/{token}`, `GET /filter/{name}/{time}/{speciality}` | ✅ Compiled |
| **`PatientController.java`** | `/patient` | `GET /{token}`, `POST /patient`, `POST /login`, `GET /{id}/{token}`, `GET /filter/{condition}/{name}/{token}` | ✅ Compiled |
| **`PrescriptionController.java`** | `${api.path}prescription` | `POST /{token}`, `GET /{appointmentId}/{token}` | ✅ Compiled |
| **`ValidationFailed.java`** | Global (`@RestControllerAdvice`) | Handles `MethodArgumentNotValidException` → `400 Bad Request` (`{"message": "..."}`) | ✅ Compiled |

* **Compilation Verification (`mvn compile`):** `BUILD SUCCESS` — 28 source files compiled cleanly with Java 17.

---

## 📋 Unit 2: Dockerizing Spring Boot Application (Ch 1 & Ch 3)

### 📁 Deliverables Created
| File | Location | Purpose |
| :--- | :--- | :--- |
| **`Dockerfile`** | `back-end/Dockerfile` | Multi-stage build: Stage 1 compiles `.jar` via `maven:3.9.9-eclipse-temurin-17`; Stage 2 runs `app.jar` on lightweight `eclipse-temurin:17.0.15_6-jre` |
| **`.dockerignore`** | `back-end/.dockerignore` | Excludes `target/`, `docs_bknd/`, `.git/`, and IDE folders from the Docker build context |

### 🛠️ Standard Docker Workflow Commands (Run inside `back-end/`)
1. **Build Image:** `docker build -t smart-clinic-backend .`
2. **Run Container:** `docker run -d -p 8080:8080 --name smart-clinic smart-clinic-backend`
3. **Tag & Push to Docker Hub:**
   * `docker tag smart-clinic-backend <username>/smart-clinic-backend:latest`
   * `docker login`
   * `docker push <username>/smart-clinic-backend:latest`
