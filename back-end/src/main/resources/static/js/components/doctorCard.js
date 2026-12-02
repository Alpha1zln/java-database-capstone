// doctorCard.js - Component that draws a neat profile card for each doctor

// We borrow deleteDoctor from doctorServices so an Admin can remove a doctor
import { deleteDoctor } from "../services/doctorServices.js";

// We borrow getPatientData from patientServices so a logged-in patient's details prefill the booking form
import { getPatientData } from "../services/patientServices.js";

// This function takes one doctor's data object and builds a visual card element for the webpage
export function createDoctorCard(doctor) {

    // Create a brand new blank box (div element) that will serve as the card frame
    const card = document.createElement("div");

    // Add the CSS class "doctor-card" so this card gets padding, shadows, and clean borders
    card.className = "doctor-card";

    // Read the current visitor's role (like 'admin', 'patient', or 'loggedPatient') from browser storage
    const role = localStorage.getItem("userRole");

    // Create a second inner box to hold the doctor's text information like name, email, and specialty
    const infoDiv = document.createElement("div");

    // Add the CSS class "doctor-info" so all doctor details are nicely spaced and aligned
    infoDiv.className = "doctor-info";

    // Fill the info box with the doctor's name, specialty, email, and available shift hours
    infoDiv.innerHTML = `
        <h3>${doctor.name}</h3>
        <p class="specialty">${doctor.specialty}</p>
        <p class="email">${doctor.email}</p>
        <div class="times">
            ${doctor.availableTimes ? doctor.availableTimes.map(t => `<span class="time-tag">${t}</span>`).join('') : ''}
        </div>
    `;

    // Create a third box that will hold action buttons (like Delete for Admin or Book for Patient)
    const actionsDiv = document.createElement("div");

    // Add the CSS class "doctor-actions" to align the buttons neatly at the bottom of the card
    actionsDiv.className = "doctor-actions";

    // Check if the person viewing this card is an Administrator
    if (role === "admin") {

        // If the viewer is an Admin, create a red Delete Doctor button
        const deleteBtn = document.createElement("button");

        // Style the button with red warning colors using the "btn-danger" class
        deleteBtn.className = "btn-danger";

        // Write the text "Delete Doctor" on the button face
        deleteBtn.textContent = "Delete Doctor";

        // Listen for when the Admin clicks this Delete button
        deleteBtn.onclick = async () => {

            // Show a popup box asking: "Are you sure you want to delete this doctor?"
            if (confirm(`Are you sure you want to delete ${doctor.name}?`)) {

                // Retrieve the Admin's secret passkey (JWT token) from browser storage
                const token = localStorage.getItem("token");

                // Call our server API to delete the doctor using their ID number and admin passkey
                const res = await deleteDoctor(doctor.id, token);

                // If the server confirms the doctor was successfully deleted from the database
                if (res && res.success) {

                    // Instantly remove this doctor's card box from the computer screen
                    card.remove();

                // If the server reported an error deleting the doctor
                } else {

                    // Show an alert popup explaining why the deletion failed
                    alert((res && res.message) ? res.message : "Failed to delete doctor.");

                // End of error check
                }

            // End of confirmation popup check
            }

        // End of delete button click listener
        };

        // Put the Delete button inside the card's button area
        actionsDiv.appendChild(deleteBtn);

    // If the viewer is NOT an admin (meaning they are a guest or logged-in patient)
    } else {

        // Create a teal "Book Now" appointment button
        const bookBtn = document.createElement("button");

        // Style the button with pleasant primary clinic colors using "btn-primary"
        bookBtn.className = "btn-primary";

        // Write the text "Book Now" on the button face
        bookBtn.textContent = "Book Now";

        // Listen for when a patient clicks this "Book Now" button
        bookBtn.onclick = async (e) => {

            // Check if the user is a guest who has not logged in with an account yet
            if (!role || role === "patient") {

                // Politely alert the guest that they need to log in before booking an appointment
                alert("Please log in as a patient to book an appointment.");

                // Stop here since guest users cannot book directly
                return;

            // End of guest check
            }

            // If the user is a logged-in patient, read their security token from browser storage
            const token = localStorage.getItem("token");

            // Ask the backend server for this logged-in patient's profile details (id, name)
            const patientData = await getPatientData(token);

            // Verify that the patient profile loaded successfully
            if (!patientData) {

                // Warn the user if their session expired and could not fetch patient data
                alert("Session expired or patient details unavailable. Please log in again.");

                // Stop execution
                return;

            // End of patientData check
            }

            // Use the already-loaded booking overlay function or load it dynamically if needed
            const overlayFn = window.showBookingOverlay || (await import("../loggedPatient.js")).showBookingOverlay;

            // Open the appointment booking overlay form prefilled with doctor and patient info
            overlayFn(e, doctor, patientData);

        // End of booking click listener
        };

        // Put the "Book Now" button inside the card's button area
        actionsDiv.appendChild(bookBtn);

    // End of Admin vs Patient button check
    }

    // Attach the doctor's info box into the main card frame
    card.appendChild(infoDiv);

    // Attach the action buttons box into the main card frame
    card.appendChild(actionsDiv);

    // Hand back the completed, beautifully styled doctor card to whoever asked for it
    return card;

// End of createDoctorCard function
}
