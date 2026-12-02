// doctorDashboard.js
// This file is the brain of the Doctor Dashboard.
// It loads the doctor's daily appointments, handles the calendar, and patient searches.

// We borrow the helper function that asks our backend database for appointments
import { getAllAppointments } from './services/appointmentRecordService.js';

// We borrow the helper function that draws a neat table row for each patient
import { createPatientRow } from './components/patientRows.js';

// We figure out today's calendar date in YYYY-MM-DD format (like 2026-11-23)
// This will be our default date so the doctor sees today's patients first
let selectedDate = new Date().toISOString().split("T")[0];

// We create a variable to hold any patient name the doctor types to search
// It starts as null because nothing has been typed yet
let patientName = null;

// We get the doctor's secret login badge (JWT token) from the browser storage
// This badge proves to the server which doctor is asking for their patients
const token = localStorage.getItem("token");

// We wait until the webpage finishes drawing all HTML elements on screen
document.addEventListener("DOMContentLoaded", () => {

    // Find the calendar date picker box on the webpage
    const datePicker = document.getElementById("datePicker");

    // If the calendar box exists on the screen
    if (datePicker) {

        // Fill the calendar box with today's date by default
        datePicker.value = selectedDate;

    // End of date picker check
    }

    // Immediately fetch and display today's appointments on screen
    loadAppointments();

    // Find the patient search text box on the webpage
    const searchBar = document.getElementById("searchBar");

    // If the search box exists
    if (searchBar) {

        // Listen every time the doctor types or deletes any letter in the search box
        searchBar.addEventListener("input", (e) => {

            // Read the typed text and remove any accidental blank spaces from the ends
            const value = e.target.value.trim();

            // If text was typed use it; if empty reset to null for the server
            patientName = value.length > 0 ? value : null;

            // Immediately reload the table to show matching patients
            loadAppointments();

        // End of search input event
        });

    // End of searchBar check
    }

    // Find the "Today" shortcut button on the webpage
    const todayButton = document.getElementById("todayButton");

    // If the "Today" button exists
    if (todayButton) {

        // Listen for when the doctor clicks the "Today" button
        todayButton.addEventListener("click", () => {

            // Reset our date variable back to today's date
            selectedDate = new Date().toISOString().split("T")[0];

            // If the calendar box exists on screen, update its displayed date too
            if (datePicker) {

                // Put today's date back in the calendar box
                datePicker.value = selectedDate;

            // End of datePicker check
            }

            // Reload the table so today's appointments are shown
            loadAppointments();

        // End of today button click event
        });

    // End of todayButton check
    }

    // Check if the calendar date picker exists to listen for date changes
    if (datePicker) {

        // Listen when the doctor clicks a different day on the calendar
        datePicker.addEventListener("change", (e) => {

            // Save the newly picked calendar date
            selectedDate = e.target.value;

            // Reload the table to show appointments for that chosen date
            loadAppointments();

        // End of calendar date change event
        });

    // End of datePicker check
    }

// End of page startup setup
});

// This main function calls the server for appointments and draws the table rows
async function loadAppointments() {

    // Find the body of our appointments table on the webpage
    const patientTableBody = document.getElementById("patientTableBody");

    // If the table body is not found on the page, stop immediately
    if (!patientTableBody) return;

    // Wipe out any old rows so our table is clean before drawing new ones
    patientTableBody.innerHTML = "";

    // Use try-catch so if anything breaks with the server, the app won't crash
    try {

        // Ask the backend server for appointments for this date, patient name, and doctor
        const response = await getAllAppointments(selectedDate, patientName, token);

        // Unwrap appointments array whether returned inside { appointments: [...] } or directly
        const appointments = Array.isArray(response) ? response : (response?.appointments || []);

        // Check if the server returned zero appointments for this day
        if (!appointments || appointments.length === 0) {

            // Put a single polite message row inside the table
            patientTableBody.innerHTML = `<tr><td colspan="5" class="noPatientRecord">No Appointments found for today.</td></tr>`;

            // Stop here since there are no patient rows to draw
            return;

        // End of zero appointments check
        }

        // Loop through each appointment returned by the server
        appointments.forEach(appointment => {

            // Create a simple patient information card object
            const patient = {

                // The patient's hospital ID number
                id: appointment.patientId,

                // The patient's full name
                name: appointment.patientName,

                // The patient's phone number
                phone: appointment.patientPhone,

                // The patient's email address (or N/A if blank)
                email: appointment.patientEmail || "N/A"

            // End of patient object
            };

            // Get the doctor ID for this appointment
            const doctorId = appointment.doctorId;

            // Get the unique appointment ID
            const appointmentId = appointment.id;

            // Build a complete table row (with patient info and prescription icon)
            const row = createPatientRow(patient, appointmentId, doctorId);

            // Add the new row to our table on the screen
            patientTableBody.appendChild(row);

        // Finished drawing this patient row
        });

    // If the internet disconnected or the server failed
    } catch (error) {

        // Log the error in the developer console logbook
        console.error("Error loading appointments:", error);

        // Show a polite error message inside the table so the doctor knows
        patientTableBody.innerHTML = `<tr><td colspan="5" class="noPatientRecord">Error loading appointments. Try again later.</td></tr>`;

    // End of try-catch block
    }

// End of loadAppointments function
}
