// This tells Java which folder package this repository file belongs to inside our backend project
package com.project.back_end.repo;

// This imports our Appointment database entity so Spring Data JPA knows which table to manage
import com.project.back_end.models.Appointment;

// This imports @Modifying to tell JPA that our custom query modifies data (INSERT, UPDATE, or DELETE)
import org.springframework.data.jpa.repository.Modifying;

// This imports @Query so we can write custom JPQL database search commands
import org.springframework.data.jpa.repository.Query;

// This imports JpaRepository which gives us built-in save, find, and delete methods automatically
import org.springframework.data.jpa.repository.JpaRepository;

// This imports @Param to safely connect Java method arguments into our custom query placeholders
import org.springframework.data.repository.query.Param;

// This imports @Repository so Spring Boot automatically implements and manages this database interface
import org.springframework.stereotype.Repository;

// This imports @Transactional so delete or update operations either fully succeed or safely roll back
import org.springframework.transaction.annotation.Transactional;

// This imports LocalDateTime so we can search appointments between specific start and end timestamps
import java.time.LocalDateTime;

// This imports List so database search methods can return multiple matching appointments
import java.util.List;

// Marks this interface as a Spring Data JPA repository component for database access
@Repository

// Extending JpaRepository gives us automatic CRUD methods for Appointment records with Long IDs
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Custom query that loads appointments for a doctor within a time window along with doctor and shift times in one trip
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.doctor d LEFT JOIN FETCH d.availableTimes WHERE d.id = :doctorId AND a.appointmentTime BETWEEN :start AND :end")

    // Finds all appointments for one doctor between two timestamps (such as start and end of a day)
    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(

            // Connects the doctor's ID number to the :doctorId placeholder in the query above
            @Param("doctorId") Long doctorId,

            // Connects the start timestamp to the :start placeholder in the query above
            @Param("start") LocalDateTime start,

            // Connects the end timestamp to the :end placeholder in the query above
            @Param("end") LocalDateTime end

    // Close findByDoctorIdAndAppointmentTimeBetween signature
    );

    // Custom query that fetches appointments for a doctor and matching patient name inside a time range in one query
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.doctor d LEFT JOIN FETCH d.availableTimes LEFT JOIN FETCH a.patient p WHERE d.id = :doctorId AND LOWER(p.name) LIKE LOWER(CONCAT('%', :patientName, '%')) AND a.appointmentTime BETWEEN :start AND :end")

    // Filters one doctor's appointments by partial case-insensitive patient name between two timestamps
    List<Appointment> findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(

            // Connects the doctor's ID number to :doctorId
            @Param("doctorId") Long doctorId,

            // Connects the typed patient name search word to :patientName
            @Param("patientName") String patientName,

            // Connects the start timestamp to :start
            @Param("start") LocalDateTime start,

            // Connects the end timestamp to :end
            @Param("end") LocalDateTime end

    // Close findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween signature
    );

    // Tells Spring Data JPA that this custom query deletes rows rather than reading data
    @Modifying

    // Wraps the bulk delete in a safe database transaction so partial deletions never happen
    @Transactional

    // Deletes every appointment belonging to the given doctor ID before deleting the doctor account
    @Query("DELETE FROM Appointment a WHERE a.doctor.id = :doctorId")

    // Removes all appointments linked to a specific doctor from the database
    void deleteAllByDoctorId(@Param("doctorId") Long doctorId);

    // Automatically generates a query to fetch every appointment booked by a given patient ID
    List<Appointment> findByPatientId(Long patientId);

    // Automatically generates a query to get a patient's appointments with a given status, sorted earliest first
    List<Appointment> findByPatient_IdAndStatusOrderByAppointmentTimeAsc(Long patientId, int status);

    // Custom query searching a patient's appointments where the doctor's name partially matches regardless of letter case
    @Query("SELECT a FROM Appointment a WHERE LOWER(a.doctor.name) LIKE LOWER(CONCAT('%', :doctorName, '%')) AND a.patient.id = :patientId")

    // Finds all appointments for a patient matching a partial doctor name
    List<Appointment> filterByDoctorNameAndPatientId(

            // Connects the typed doctor name search string to :doctorName
            @Param("doctorName") String doctorName,

            // Connects the patient's ID number to :patientId
            @Param("patientId") Long patientId

    // Close filterByDoctorNameAndPatientId signature
    );

    // Custom query filtering a patient's appointments by both partial doctor name (ignoring case) and status code
    @Query("SELECT a FROM Appointment a WHERE LOWER(a.doctor.name) LIKE LOWER(CONCAT('%', :doctorName, '%')) AND a.patient.id = :patientId AND a.status = :status")

    // Finds a patient's appointments matching both a partial doctor name and a status code
    List<Appointment> filterByDoctorNameAndPatientIdAndStatus(

            // Connects the typed doctor name search string to :doctorName
            @Param("doctorName") String doctorName,

            // Connects the patient's ID number to :patientId
            @Param("patientId") Long patientId,

            // Connects the status code (e.g., 0 or 1) to :status
            @Param("status") int status

    // Close filterByDoctorNameAndPatientIdAndStatus signature
    );

    // Tells Spring Data JPA that this query modifies an existing row in the database
    @Modifying

    // Wraps the status update inside a safe database transaction
    @Transactional

    // Custom query to directly change the status code (e.g. Scheduled -> Completed) of one appointment
    @Query("UPDATE Appointment a SET a.status = :status WHERE a.id = :id")

    // Updates the appointment status for the matching appointment ID
    void updateStatus(@Param("status") int status, @Param("id") long id);

// Close the AppointmentRepository interface
}
