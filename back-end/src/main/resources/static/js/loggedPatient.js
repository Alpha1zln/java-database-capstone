// loggedPatient.js - Controls logged-in patient doctor browsing, live filtering, and booking overlay

// We borrow getDoctors and filterDoctors to load and filter clinic doctors from the backend
import { getDoctors, filterDoctors } from './services/doctorServices.js';

// We borrow createDoctorCard to draw visual cards for each doctor
import { createDoctorCard } from './components/doctorCard.js';

// We borrow bookAppointment to send confirmed appointment bookings to our backend server
import { bookAppointment } from './services/appointmentRecordService.js';

// Wait until the webpage finishes loading all HTML elements before running startup tasks
document.addEventListener("DOMContentLoaded", () => {

  // Immediately fetch and display all clinic doctors on the logged-in patient page
  loadDoctorCards();

  // Attach input listener to the doctor name search bar if it exists on this page
  const searchBar = document.getElementById("searchBar");

  // If the search bar exists, trigger filtering whenever text changes
  if (searchBar) searchBar.addEventListener("input", filterDoctorsOnChange);

  // Attach change listener to the AM/PM time dropdown if it exists on this page
  const filterTime = document.getElementById("filterTime");

  // If the time filter dropdown exists, trigger filtering whenever selection changes
  if (filterTime) filterTime.addEventListener("change", filterDoctorsOnChange);

  // Attach change listener to the specialty dropdown if it exists on this page
  const filterSpecialty = document.getElementById("filterSpecialty");

  // If the specialty dropdown exists, trigger filtering whenever selection changes
  if (filterSpecialty) filterSpecialty.addEventListener("change", filterDoctorsOnChange);

// End of DOMContentLoaded startup block
});

// Fetches all doctors from the server and builds doctor cards inside the #content container
function loadDoctorCards() {

  // Ask the backend server for all registered doctors
  getDoctors()

    // When the server responds with the array of doctors
    .then(doctors => {

      // Locate the #content container where doctor cards appear
      const contentDiv = document.getElementById("content");

      // If #content exists, wipe old items and render fresh doctor cards
      if (contentDiv) {

        // Clear any previous content
        contentDiv.innerHTML = "";

        // Create and append a card for each doctor
        doctors.forEach(doctor => {

          // Build one doctor card element
          const card = createDoctorCard(doctor);

          // Add the card onto the webpage
          contentDiv.appendChild(card);

        // End of doctor loop
        });

      // End of contentDiv check
      }

    // End of then handler
    })

    // Log any network or server errors safely
    .catch(error => {

      // Write error details to developer console
      console.error("Failed to load doctors:", error);

    // End of catch block
    });

// End of loadDoctorCards
}

// Opens the animated appointment booking overlay when a logged-in patient clicks "Book Now"
export function showBookingOverlay(e, doctor, patient) {

  // Create the circular animated background ripple effect starting near the clicked button
  const ripple = document.createElement("div");

  // Give the ripple its CSS animation class
  ripple.classList.add("ripple-overlay");

  // Position the ripple starting point horizontally at the mouse click location
  ripple.style.left = `${e.clientX}px`;

  // Position the ripple starting point vertically at the mouse click location
  ripple.style.top = `${e.clientY}px`;

  // Add the ripple overlay into the page body
  document.body.appendChild(ripple);

  // Start expanding the ripple smoothly right after adding it
  setTimeout(() => ripple.classList.add("active"), 50);

  // Create the bottom slide-up booking form popup container
  const modalApp = document.createElement("div");

  // Apply modalApp CSS styling to slide in cleanly from the bottom
  modalApp.classList.add("modalApp");

  // Get today's date (YYYY-MM-DD) so the patient cannot accidentally pick a past calendar date
  const todayStr = new Date().toISOString().split("T")[0];

  // Fill the booking popup with read-only patient/doctor info, date picker, time slots, and buttons
  modalApp.innerHTML = `
    <h2>Book Appointment</h2>
    <input class="input-field" type="text" value="${patient.name}" disabled />
    <input class="input-field" type="text" value="${doctor.name}" disabled />
    <input class="input-field" type="text" value="${doctor.specialty}" disabled/>
    <input class="input-field" type="email" value="${doctor.email}" disabled/>
    <input class="input-field" type="date" id="appointment-date" min="${todayStr}" />
    <select class="input-field" id="appointment-time">
      <option value="">Select time</option>
      ${(doctor.availableTimes || []).map(t => `<option value="${t}">${t}</option>`).join('')}
    </select>
    <div style="display: flex; gap: 12px; justify-content: center;">
      <button class="confirm-booking">Confirm Booking</button>
      <button class="cancel-booking" style="padding: 10px 20px; background: #64748b; color: #fff; border: none; cursor: pointer;">Cancel</button>
    </div>
  `;

  // Attach the booking popup form onto the page body
  document.body.appendChild(modalApp);

  // Slide the booking popup neatly up into view
  setTimeout(() => modalApp.classList.add("active"), 200);

  // Allow the patient to dismiss the booking popup cleanly by clicking Cancel
  modalApp.querySelector(".cancel-booking").addEventListener("click", () => {

    // Remove the background ripple effect
    ripple.remove();

    // Remove the booking popup box
    modalApp.remove();

  // End of cancel handler
  });

  // Listen for clicks on "Confirm Booking" to submit the appointment to our backend server
  modalApp.querySelector(".confirm-booking").addEventListener("click", async () => {

    // Read the chosen calendar date from the date input
    const date = modalApp.querySelector("#appointment-date").value;

    // Read the chosen 1-hour slot string from the time dropdown
    const time = modalApp.querySelector("#appointment-time").value;

    // Make sure the patient picked both a calendar date and a time slot before sending
    if (!date || !time) {

      // Prompt the patient to fill in both date and time
      alert("Please select both a date and an appointment time slot.");

      // Stop here until both inputs are provided
      return;

    // End of date/time validation
    }

    // Read the patient's JWT login token from browser storage
    const token = localStorage.getItem("token");

    // Extract just the starting HH:mm part (for example "09:00" from "09:00-10:00")
    const startTime = time.split('-')[0].trim();

    // Build the exact Appointment JSON object expected by our Spring Boot controller
    const appointment = {
      doctor: { id: doctor.id },
      patient: { id: patient.id },
      appointmentTime: `${date}T${startTime}:00`,
      status: 0
    };

    // Send the booking request to the server and wait for confirmation
    const { success, message } = await bookAppointment(appointment, token);

    // If the backend confirmed the appointment was saved
    if (success) {

      // Show a friendly confirmation popup
      alert("Appointment Booked successfully");

      // Clean up the ripple background
      ripple.remove();

      // Close and remove the booking modal
      modalApp.remove();

    // If the backend returned a conflict or error message
    } else {

      // Show the exact server error reason (such as slot already booked)
      alert("❌ Failed to book an appointment :: " + message);

    // End of success check
    }

  // End of confirm booking listener
  });

// End of showBookingOverlay function
}

// Make showBookingOverlay reachable directly from doctorCard.js
window.showBookingOverlay = showBookingOverlay;

// Reads search bar, time dropdown, and specialty dropdown and refreshes matching doctor cards
function filterDoctorsOnChange() {

  // Read typed search text and remove extra blank spaces
  const searchBar = document.getElementById("searchBar").value.trim();

  // Read selected AM/PM shift filter
  const filterTime = document.getElementById("filterTime").value;

  // Read selected medical specialty filter
  const filterSpecialty = document.getElementById("filterSpecialty").value;

  // Convert blank values to null so backend knows which filters to skip
  const name = searchBar.length > 0 ? searchBar : null;

  // Convert blank time to null
  const time = filterTime.length > 0 ? filterTime : null;

  // Convert blank specialty to null
  const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

  // Call backend filter endpoint via doctorServices
  filterDoctors(name, time, specialty)

    // Handle the filtered array returned by filterDoctors
    .then(response => {

      // Safely handle response whether returned directly as an Array or inside .doctors
      const doctors = Array.isArray(response) ? response : (response.doctors || []);

      // Locate the #content card grid
      const contentDiv = document.getElementById("content");

      // Clear previous cards
      contentDiv.innerHTML = "";

      // If matching doctors exist, draw and append their cards
      if (doctors.length > 0) {

        // Loop through each matching doctor
        doctors.forEach(doctor => {

          // Create one card element
          const card = createDoctorCard(doctor);

          // Append card onto the webpage
          contentDiv.appendChild(card);

        // End of doctor loop
        });

      // If zero doctors matched the selected filters
      } else {

        // Show helpful empty state message
        contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";

      // End of count check
      }

    // End of then callback
    })

    // Handle any unexpected filter request errors
    .catch(error => {

      // Log failure details to console
      console.error("Failed to filter doctors:", error);

      // Alert user of filter failure
      alert("❌ An error occurred while filtering doctors.");

    // End of catch callback
    });

// End of filterDoctorsOnChange
}

// Helper utility function to render any provided array of doctor objects onto the dashboard
export function renderDoctorCards(doctors) {

  // Locate the #content container
  const contentDiv = document.getElementById("content");

  // Clear existing cards
  contentDiv.innerHTML = "";

  // Loop through every doctor and append their card
  doctors.forEach(doctor => {

    // Create card DOM node
    const card = createDoctorCard(doctor);

    // Append card to #content
    contentDiv.appendChild(card);

  // End of loop
  });

// End of renderDoctorCards
}
