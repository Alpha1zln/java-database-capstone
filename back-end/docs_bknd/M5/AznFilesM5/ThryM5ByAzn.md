


# REPOSITORY

---------------------------------------
```
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) AND LOWER(d.specialty) = LOWER(:specialty)")
 :name,, :specialty.......... EXPLAIN THS 2
🔍 Understanding :name and :specialty in 
DoctorRepository.java
Look at lines 44–54 of DoctorRepository.java:
``` 



**


@Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) AND LOWER(d.specialty) = LOWER(:specialty)")
List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(
        @Param("name") String name,
        @Param("specialty") String specialty
);
Notice the colon (:) in :name and :specialty. They are Named Placeholders (Fill-in-the-Blank Slots) inside the database query!

🔄 How the Connection Works

```
Java Method Call:   findByName...("john", "Cardiologist")
                                    │          │
                                    ▼          ▼
@Param Binding:            @Param("name")   @Param("specialty")
                                    │          │
                                    ▼          ▼
JPQL Query Slots:              :name       :specialty
```

@Param("name") String name takes whatever text you passed into Java ("john") and drops it safely into the :name slot.
@Param("specialty") String specialty takes the chosen specialty ("Cardiologist") and drops it safely into the :specialty slot.
After filling in those two blanks, the query becomes:

LOWER(CONCAT('%', 'john', '%')) ➡️ '%john%' (matches "Dr. John Doe", "Johnny", etc.)
LOWER('Cardiologist') ➡️ 'cardiologist' (matches "Cardiologist" regardless of uppercase/lowercase)
💡 Three Ways to Understand :name and :specialty
🛋️ Layman Language:

Imagine a fill-in-the-blank slip at a clinic reception:
"Please find any Doctor whose name sounds like [ :name ] AND whose department is [ :specialty ]."

Instead of writing a brand new paper slip for every single doctor search, you leave two blanks (:name and :specialty). The @Param tag is the rubber stamp that copies whatever the user typed on screen right into those two blanks safely!
💻 Simple Tech Language:

:name and :specialty are JPQL Named Parameters (prefixed with :).
Spring Data JPA links Java method parameters to these query placeholders using @Param("name") and @Param("specialty").
Under the hood, Hibernate converts :name and :specialty into JDBC prepared statement parameters (?), automatically escaping special characters and preventing SQL Injection attacks.
👔 Interview Language (IVW):

":name and :specialty are JPQL named bind parameters bound to Java arguments via Spring Data's @Param annotation. Unlike string concatenation, named parameter binding compiles into parameterized JDBC PreparedStatement placeholders (?), which prevents SQL injection vulnerabilities and allows the database engine to cache and reuse compiled query execution plans."

-------------------------------------------------------------------

🔍 What is JPQL (Java Persistence Query Language)?
💡 Three Ways to Understand JPQL

🛋️ Layman Language:

Imagine a hospital translator who speaks Java, while your database (MySQL) only speaks SQL.
Instead of you manually translating Java words (Doctor, availableTimes, a.doctor.name) into raw database table words (doctor, doctor_available_times, JOIN doctor d ON a.doctor_id = d.id), you write JPQL — a query language that looks like SQL, but uses your Java class names and Java variable names! Hibernate (the translator) converts your JPQL into real MySQL queries automatically.

💻 Simple Tech Language:

JPQL (Java Persistence Query Language) is an object-oriented query language built into JPA (Java Persistence API).
In normal SQL, you query database tables and columns (SELECT * FROM appointment JOIN doctor...).
In JPQL, you query Java @Entity classes and their Java fields (SELECT a FROM Appointment a LEFT JOIN FETCH a.doctor d).
Hibernate translates JPQL into the exact SQL dialect of whatever database you are using (MySQL, PostgreSQL, H2, etc.).

👔 Interview Language (IVW):

"JPQL is JPA's database-agnostic, object-oriented query language that operates directly against the entity domain model (classes, attributes, and association paths) rather than physical relational tables and columns. Hibernate translates JPQL ASTs into vendor-specific parameterized SQL at runtime, preserving database portability and leveraging entity relationships."
⚖️ Side-by-Side Comparison Using Our Clinic Project

Look at our query in DoctorRepository.java:

Aspect	JPQL (What We Write in Java)	Native SQL (What MySQL Actually Runs)
Targets	Java @Entity class (Doctor) & Java fields (d.name, d.specialty)	Database table (doctor) & column names (name, specialty)
Example Query	SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))	SELECT * FROM doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', ?, '%'))
Table Joins	Navigates Java relationships automatically: FROM Appointment a LEFT JOIN FETCH a.doctor	Must manually specify foreign keys: FROM appointment a LEFT JOIN doctor d ON a.doctor_id = d.id
Database Portability	Works on MySQL, Postgres, Oracle with zero code changes	Tied to specific SQL vendor syntax (LIMIT vs TOP, etc.)


📌 Quick Memory Trick for Interviews
SQL queries Tables & Columns.
JPQL queries Java Classes & Fields (and Hibernate turns it into SQL for you!).


-------------------------------------------------------------------




-------------------------------------------------------------------
-------------------------------------------------------------------

Here are all 10 Module 5 questions with their options, the correct answer, and a simple 2–4 line explanation for each:

1. Question 1

Which annotation is used to handle REST API requests in a Spring controller?

@Component
@Controller
@RestController
@Service

✅ Answer: @RestController
Explanation: @RestController tells Spring Boot that this class handles web API requests and sends data back directly as JSON text (instead of returning an HTML webpage like @Controller does). It combines @Controller and @ResponseBody into one shortcut.

2. Question 2

What is the primary purpose of using GitHub Actions in a CI/CD workflow?

To monitor user activity on GitHub
To deploy to production servers
To automate tasks such as linting, building, and testing code
To create frontend UI components

✅ Answer: To automate tasks such as linting, building, and testing code
Explanation: GitHub Actions works like an automatic quality checker inside GitHub. Whenever you push code or open a pull request, it automatically checks code style (linting), compiles your project, and runs tests so bugs are caught right away.

3. Question 3

Which annotation is used to mark a class as a Spring-managed service component?

@Service
@Inject
@Component
@Bean

✅ Answer: @Service
Explanation: @Service labels a Java class as part of the business logic layer (where rules, calculations, and decisions happen, like DoctorService or AppointmentService). Spring automatically creates and manages that object so controllers can easily use it.

4. Question 4

Which file extension is used to define a GitHub Actions workflow?

.json
.yml
.js
.git

✅ Answer: .yml
Explanation: GitHub Actions workflow files are written in YAML (Yet Another Markup Language), which uses .yml (or .yaml) files saved inside .github/workflows/. YAML uses simple readable indentation instead of heavy brackets.

5. Question 5

What is the main benefit of using DTOs in a Spring Boot application?

They decouple internal models from external representations
They allow faster API deployment
They generate repositories automatically
They increase database speed

✅ Answer: They decouple internal models from external representations
Explanation: A DTO (Data Transfer Object) keeps your internal database table classes separate from what you send over the internet. This lets you share only the safe, needed fields with the frontend while hiding sensitive fields (like passwords) and avoiding messy data loops.

6. Question 6

What command is used to compile a Maven project in the GitHub Actions workflow?

mvn build
./mvnw clean compile
mvn compile tests
./mvnw run

✅ Answer: ./mvnw clean compile
Explanation: ./mvnw runs the Maven Wrapper included inside the project, clean wipes away old compiled files so you start fresh, and compile checks all Java files and pom.xml libraries to confirm everything builds cleanly with zero syntax errors.

7. Question 7

Which annotation is used to validate incoming DTOs in controller methods?

@ValidatedField
@Valid
@Check
@ValidatedInput

✅ Answer: @Valid
Explanation: Placing @Valid before @RequestBody in a controller method tells Spring to automatically check rules like @NotNull, @Email, @Size, and @Future before running your code. If anything fails, ValidationFailed catches it and returns a neat 400 Bad Request error.

8. Question 8

Which of the following Dockerfile features helps reduce image size?

Including multiple base images
Using only JDK
Using multi-stage builds
Exposing fewer ports

✅ Answer: Using multi-stage builds
Explanation: In a multi-stage build, Stage 1 uses heavy tools (Maven + JDK) to compile your code into a .jar file, and Stage 2 copies only that finished .jar into a small Java runner (JRE) image. Leaving the heavy build tools behind makes the final Docker image much smaller and faster.

9. Question 9

What Spring annotation enables binding a path segment from the URL to a method parameter?

@Param
@InputVar
@PathVariable
@QueryParam

✅ Answer: @PathVariable
Explanation: @PathVariable grabs values straight out of the URL address itself (like grabbing id and token from /doctor/5/eyJ...) and passes them directly into your Java controller method's parameters.

10. Question 10

Which linter is used to check Dockerfiles in the GitHub Actions workflow?

DockLint
Prettier
Hadolint
ESLint

✅ Answer: Hadolint
Explanation: Hadolint is a specialized Dockerfile checker (linter) that scans your Dockerfile for syntax mistakes, security risks, and image-size best practices inside CI pipelines like GitHub Actions.


-------------------------------------------------------------------




-------------------------------------------------------------------




-------------------------------------------------------------------




-------------------------------------------------------------------




-------------------------------------------------------------------




-------------------------------------------------------------------




-------------------------------------------------------------------




-------------------------------------------------------------------



