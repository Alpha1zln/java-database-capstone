// This tells Java which folder package this DTO file belongs to inside our 
// backend project
package com.project.back_end.DTO;

// This imports LocalDate so we can store just the "calendar date" part (like 2026-12-01)
import java.time.LocalDate;

// This imports LocalDateTime so we can store "both calendar date and clock time" together
import java.time.LocalDateTime;

// This imports LocalTime so we can store just the "clock time" part (like 10:30 AM)
import java.time.LocalTime;

// This defines our AppointmentDTO class, a simple messenger envelope for 
// sending appointment info to the frontend
public class AppointmentDTO {

    // Stores the unique database ID number of this specific appointment
    private Long id;

    // Stores only the doctor's ID number instead of the entire heavy Doctor object
    private Long doctorId;

    // Stores the full name of the doctor assigned to this appointment
    private String doctorName;

    // Stores only the patient's ID number instead of the entire heavy Patient object
    private Long patientId;

    // Stores the full name of the patient who booked this appointment
    private String patientName;

    // Stores the patient's email address for contact or display on the dashboard
    private String patientEmail;

    // Stores the patient's phone number so the doctor or clinic can reach them
    private String patientPhone;

    // Stores the patient's home address from their profile
    private String patientAddress;

    // Stores the scheduled start date and time when the appointment will take place
    private LocalDateTime appointmentTime;

    // Stores the appointment status code (for example: 0 means Scheduled, 1 means Completed)
    private int status;

    // Derived field that automatically holds only the calendar date extracted from appointmentTime
    private LocalDate appointmentDate;

    // Derived field that automatically holds only the clock time extracted from appointmentTime
    private LocalTime appointmentTimeOnly;

    // Derived field that automatically calculates when the 1-hour appointment will finish
    private LocalDateTime endTime;

    // Constructor method that receives the 10 core appointment details and fills in all fields
    public AppointmentDTO(Long id, Long doctorId, String doctorName, Long patientId, 
        String patientName, String patientEmail, String patientPhone, 
        String patientAddress, LocalDateTime appointmentTime, int status) {

        // Save the unique appointment ID into this object
        this.id = id;

        // Save the doctor's ID into this object
        this.doctorId = doctorId;

        // Save the doctor's full name into this object
        this.doctorName = doctorName;

        // Save the patient's ID into this object
        this.patientId = patientId;

        // Save the patient's full name into this object
        this.patientName = patientName;

        // Save the patient's email address into this object
        this.patientEmail = patientEmail;

        // Save the patient's phone number into this object
        this.patientPhone = patientPhone;

        // Save the patient's home address into this object
        this.patientAddress = patientAddress;

        // Save the full start date and time into this object
        this.appointmentTime = appointmentTime;

        // Save the numeric status code into this object
        this.status = status;

        // Check that appointmentTime is not empty before extracting date, time, and end time
        if (appointmentTime != null) {

            // Extract just the calendar date (year-month-day) from the full timestamp
            this.appointmentDate = appointmentTime.toLocalDate();

            // Extract just the clock time (hour:minute:second) from the full timestamp
            this.appointmentTimeOnly = appointmentTime.toLocalTime();

            // Add 1 hour to the start time to automatically calculate the appointment end time
            this.endTime = appointmentTime.plusHours(1);

        // Close the null check
        }

    // Close the constructor
    }

    // Getter method allowing Spring Boot to read the appointment ID when converting to JSON
    public Long getId() {

        // Return the saved appointment ID
        return id;

    // Close getId
    }

    // Getter method allowing Spring Boot to read the doctor's ID
    public Long getDoctorId() {

        // Return the saved doctor ID
        return doctorId;

    // Close getDoctorId
    }

    // Getter method allowing Spring Boot to read the doctor's full name
    public String getDoctorName() {

        // Return the saved doctor name
        return doctorName;

    // Close getDoctorName
    }

    // Getter method allowing Spring Boot to read the patient's ID
    public Long getPatientId() {

        // Return the saved patient ID
        return patientId;

    // Close getPatientId
    }

    // Getter method allowing Spring Boot to read the patient's full name
    public String getPatientName() {

        // Return the saved patient name
        return patientName;

    // Close getPatientName
    }

    // Getter method allowing Spring Boot to read the patient's email address
    public String getPatientEmail() {

        // Return the saved patient email
        return patientEmail;

    // Close getPatientEmail
    }

    // Getter method allowing Spring Boot to read the patient's phone number
    public String getPatientPhone() {

        // Return the saved patient phone number
        return patientPhone;

    // Close getPatientPhone
    }

    // Getter method allowing Spring Boot to read the patient's home address
    public String getPatientAddress() {

        // Return the saved patient address
        return patientAddress;

    // Close getPatientAddress
    }

    // Getter method allowing Spring Boot to read the full appointment date and time
    public LocalDateTime getAppointmentTime() {

        // Return the saved appointment timestamp
        return appointmentTime;

    // Close getAppointmentTime
    }

    // Getter method allowing Spring Boot to read the numeric appointment status
    public int getStatus() {

        // Return the saved appointment status code
        return status;

    // Close getStatus
    }

    // Getter method allowing Spring Boot to read the extracted calendar date
    public LocalDate getAppointmentDate() {

        // Return the calculated appointment date
        return appointmentDate;

    // Close getAppointmentDate
    }

    // Getter method allowing Spring Boot to read the extracted clock time
    public LocalTime getAppointmentTimeOnly() {

        // Return the calculated clock time
        return appointmentTimeOnly;

    // Close getAppointmentTimeOnly
    }

    // Getter method allowing Spring Boot to read the calculated 1-hour end time
    public LocalDateTime getEndTime() {

        // Return the calculated end timestamp
        return endTime;

    // Close getEndTime
    }

// Close the AppointmentDTO class
}
