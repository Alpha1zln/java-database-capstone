# Module 5 — Core Backend & Security Theory (Unit 1: Ch 1–4)

---

## 1. Spring Framework vs. Spring Boot
* **🛋️ Layman Language:**
  * **Spring Framework** is like buying loose wood, nails, and tools to custom-build a house from scratch.
  * **Spring Boot** is like buying a ready-to-assemble smart home kit where plumbing, wiring, and roof supports already work together out of the box.
* **💻 Simple Tech Language:**
  * Spring Framework requires manual XML/Java configuration and external application servers. Spring Boot provides auto-configuration, embedded Tomcat servers, and starter dependencies (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`) for rapid production readiness.
* **👔 Interview Language (IVW):**
  * *"Spring Boot builds atop the core Spring ecosystem by eliminating boilerplate configuration via opinionated defaults, classpath-driven `@EnableAutoConfiguration`, and embedded servlet containers for cloud-native microservice packaging."*

---

## 2. Key Annotations in Spring Boot
* `@SpringBootApplication`: Combines `@Configuration`, `@EnableAutoConfiguration`, and `@ComponentScan` in the main entry class.
* `@RestController`: Combines `@Controller` + `@ResponseBody`, returning serialized JSON/XML domain objects directly instead of HTML templates.
* `@Service`: Marks business-logic classes as Spring-managed beans eligible for Dependency Injection.
* `@Repository`: Marks data-access components and enables automatic database exception translation.
* `@Entity`: Maps a Java class to a relational database table via JPA/Hibernate.
* `@Valid`: Triggers JSR-380 Bean Validation rules on incoming DTO payloads.

---

## 3. Why Use DTOs (Data Transfer Objects)?
* **🛋️ Layman Language:**
  * Think of a DTO like a sanitized hospital slip handed to a patient: it shows only their appointment time, doctor name, and room number — NOT the doctor's encrypted password or the hospital's internal financial tables.
* **💻 Simple Tech Language:**
  * DTOs decouple external API JSON contracts from internal database entities (`@Entity`). They prevent circular JSON serialization loops (e.g., `Doctor -> Appointment -> Doctor`), avoid LazyInitialization exceptions, and hide sensitive fields like password hashes.
* **👔 Interview Language (IVW):**
  * *"DTOs enforce clean boundary abstraction between persistence and presentation layers, mitigating over-posting vulnerabilities, shielding internal schemas from breaking API changes, and optimizing payload serialization size."*

---

## 4. Spring Security & CSRF Concepts (Ch 2–3)
* **Authentication vs. Authorization:** Authentication verifies *who you are* (login credentials / JWT); Authorization checks *what you are allowed to do* (Admin vs. Doctor vs. Patient permissions).
* **CSRF (Cross-Site Request Forgery):** An attack where a malicious third-party site tricks a logged-in user's browser into sending an unwanted authenticated request (using session cookies). Stateful form-based apps defend with CSRF tokens; stateless REST APIs defend with `Authorization: Bearer <JWT>` headers.
* **Password Hashing (`BCryptPasswordEncoder`):** Never store plain-text passwords; hash them with salt using BCrypt before persisting.

---

## 5. Spring Data JPA vs. MongoRepository (Ch 4 — Repositories)
* **Derived Query Methods (`findBy...`):** Spring Data reads method names (like `findByEmailOrPhone`) and automatically writes the SQL/Mongo query at startup.
* **Custom JPQL (`@Query`):** Used when joins or case-insensitive pattern matching (`LOWER`, `LIKE`, `CONCAT`, `LEFT JOIN FETCH`) are needed across related tables.
* **`LEFT JOIN FETCH`:** Prevents N+1 SQL query problems by loading child entities (`doctor`, `availableTimes`, `patient`) in a single SQL `JOIN` query instead of firing extra queries per row.
* **`@Modifying` + `@Transactional`:** Required on JPQL `DELETE`/`UPDATE` queries (`deleteAllByDoctorId`, `updateStatus`) so Spring executes them cleanly inside an atomic database transaction.

---

## 6. Service Layer & JWT Architecture (Ch 4 — Services)
* **Constructor Injection (`private final`):** Guarantees immutable dependencies, null-safety, and clean unit testing without field injection (`@Autowired` on fields).
* **`@Transactional` & Open-In-View (`false`):** Since `spring.jpa.open-in-view=false`, lazy `@ElementCollection` fields (`doctor.availableTimes`) must be read inside `@Transactional` methods before returning entities to JSON serializers.
* **JWT (JSON Web Token — JJWT 0.12.6):** Self-contained, HMAC-SHA256 signed token carrying `subject` (email/username), `issuedAt`, and `expiration` (7 days). Stateless authentication removes server session memory overhead.
* **Circular Dependency Avoidance:** `TokenService` → Repositories; `DoctorService`/`PatientService` → Repositories + `TokenService`; `Service` → `DoctorService` + `PatientService`; `AppointmentService` → `Service`. Strict DAG (Directed Acyclic Graph) prevents Spring bean cycles.

---

## 7. Controllers, Validation & Global Exception Handling (Ch 4 — Controllers)
* **`@RestController` vs `@Controller`:** `@RestController` combines `@Controller` + `@ResponseBody`, automatically serializing return objects (`Map`, `ResponseEntity`, DTOs) directly to JSON. `@Controller` returns Thymeleaf HTML template view names.
* **Parameter Binding Annotations:**
  * `@RequestBody`: Deserializes HTTP JSON payload body into a Java DTO or Entity.
  * `@PathVariable`: Extracts dynamic values directly from URL path templates (`/{id}/{token}`).
  * `@Valid`: Activates JSR-380 Bean Validation (`@NotNull`, `@Email`, `@Pattern`, `@Future`) on incoming request bodies prior to controller execution.
* **`@RestControllerAdvice` + `@ExceptionHandler`:** Centralizes validation error handling (`MethodArgumentNotValidException`) across every REST controller, converting field failures into clean `400 Bad Request` JSON responses instead of ugly stack traces.

---

## 8. Docker & Multi-Stage Builds (Unit 2)
* **Image vs Container (Simple):** A **Docker Image** is like a frozen recipe/blueprint box; a **Docker Container** is the live running kitchen created from that recipe box.
* **Multi-Stage Build:**
  * **Stage 1 (`builder`):** Uses full Maven + JDK (tools needed to build code into a `.jar` file).
  * **Stage 2 (final image):** Copies ONLY `app.jar` into a slim JRE (Java runner only), leaving heavy Maven tools behind so the final image is small, fast, and safer.
* **Best Practices:** Use `.dockerignore`, pin exact image versions, avoid running as `root` in production, and inject secrets/DB URLs using environment variables (`-e`) at runtime.

---

## 9. Continuous Integration (CI) & GitHub Actions (Unit 3)
* **CI (Continuous Integration):** Automatically checking, linting (checking code style), and compiling your code every time someone pushes changes to GitHub — catching bugs early instead of finding them weeks later.
* **GitHub Actions:** GitHub's built-in automation system configured with **YAML** files stored inside `.github/workflows/`.
* **Key YAML Parts:**
  * `name:` Friendly title shown in the GitHub Actions tab.
  * `on: [push, pull_request]` Events that wake up the automation.
  * `jobs:` -> `runs-on: ubuntu-latest` -> `steps:` Step-by-step commands run on a fresh Linux cloud computer.
* **Tools Used:**
  * **HTMLHint / Stylelint / ESLint:** Style and syntax checkers for HTML, CSS, and JavaScript.
  * **Checkstyle:** Java style checker (using Google Java Style rules).
  * **Hadolint:** Dockerfile checker that catches bad practices and security issues.
