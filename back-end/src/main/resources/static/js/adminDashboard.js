// adminDashboard.js
// This file is the brain of the Admin Dashboard.
// It controls showing doctors, searching them, and adding new doctors.

// We borrow helper tools from doctorServices to talk to our database
// getDoctors grabs all doctors, saveDoctor adds a new one, filterDoctors searches them
import { getDoctors, saveDoctor, filterDoctors } from './services/doctorServices.js';

// We borrow the openModal tool so we can open the popup form when adding a doctor
import { openModal } from './components/modals.js';

// We borrow the createDoctorCard tool which draws a neat card box for each doctor
import { createDoctorCard } from './components/doctorCard.js';

// We wait until the webpage finishes loading all its HTML elements
// Once ready, we run our startup code inside this block
document.addEventListener("DOMContentLoaded", () => {

    // As soon as the page opens, we immediately fetch and show all doctor cards
    loadDoctorCards();

    // Locate the "Add Doctor" button created by header.js in the top bar
    const addDocBtn = document.getElementById("addDocBtn");

    // If the button exists, connect clicking it to open the Add Doctor popup form
    if (addDocBtn) addDocBtn.addEventListener("click", () => openModal("addDoctor"));

// End of the page load setup
});

// This main function calls the server to get all doctors and show them on screen
export function loadDoctorCards() {

    // Ask our backend server: "Please give me the list of all doctors"
    getDoctors()

        // When the server successfully answers back with the doctors list
        .then(doctors => {

            // Find the main empty board on our webpage where cards are displayed
            const contentDiv = document.getElementById("content");

            // Wipe the board clean so we don't have any old cards lying around
            contentDiv.innerHTML = "";

            // Go through each doctor in the list one by one
            doctors.forEach(doctor => {

                // Build a nice white card box with this doctor's details and buttons
                const card = createDoctorCard(doctor);

                // Pin this doctor's card onto our webpage board
                contentDiv.appendChild(card);

            // Finished with this doctor, move to the next one
            });

        // Finished handling the server's doctor list
        })

        // If the internet broke or the server crashed, catch the problem here
        .catch(error => {

            // Print the error in the secret developer console logbook for debugging
            console.error("Failed to load doctors:", error);

        // End of error catch
        });

// End of loadDoctorCards function
}

// Watch the search box: every time the admin types or deletes a letter, run our filter
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);

// Watch the time dropdown: when the admin picks Morning (AM) or Afternoon (PM), run our filter
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);

// Watch the specialty dropdown: when the admin picks Heart, Skin, Bones, etc., run our filter
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

// This function filters the doctors list whenever the admin types or changes dropdowns
export function filterDoctorsOnChange() {

    // Read the text typed in the search bar and remove accidental spaces from ends
    const searchBar = document.getElementById("searchBar").value.trim();

    // Read which time option was chosen from the time dropdown (AM, PM, or empty)
    const filterTime = document.getElementById("filterTime").value;

    // Read which medical specialty was chosen from the specialty dropdown
    const filterSpecialty = document.getElementById("filterSpecialty").value;

    // If search text exists use it; if empty set to null so backend knows it is blank
    const name = searchBar.length > 0 ? searchBar : null;

    // If a time was picked use it; if empty set to null
    const time = filterTime.length > 0 ? filterTime : null;

    // If a specialty was picked use it; if empty set to null
    const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

    // Send the 3 choices to our server to get only the matching doctors
    filterDoctors(name, time, specialty)

        // When the server returns the filtered doctors list
        .then(response => {

            // Handle response safely whether returned directly as an array or inside .doctors
            const doctors = Array.isArray(response) ? response : (response.doctors || []);

            // Find the board on our webpage where cards are shown
            const contentDiv = document.getElementById("content");

            // Wipe the board clean to prepare for the new filtered cards
            contentDiv.innerHTML = "";

            // Check if the server found at least one doctor matching our search
            if (doctors && doctors.length > 0) {

                // Loop through each matching doctor found
                doctors.forEach(doctor => {

                    // Draw a card for this matching doctor
                    const card = createDoctorCard(doctor);

                    // Pin the card onto our webpage board
                    contentDiv.appendChild(card);

                // Finished drawing this card
                });

            // If zero doctors matched what was typed or selected
            } else {

                // Show a friendly message on screen explaining no doctors matched
                contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";

            // End of matching check
            }

        // Finished handling filtered response
        })

        // If something went wrong while filtering (like lost connection)
        .catch(error => {

            // Log the error in the developer console
            console.error("Failed to filter doctors:", error);

            // Pop up an alert on screen telling the admin that filtering failed
            alert("❌ An error occurred while filtering doctors.");

        // End of filter error catch
        });

// End of filterDoctorsOnChange function
}

// We attach this function to window so the "Save" button in the popup form can call it
window.adminAddDoctor = async function () {

    // Use try-catch to safely handle any unexpected errors during adding
    try {

        // Read the doctor's full name from the popup form input box
        const name = document.getElementById("doctorName").value.trim();

        // Read the doctor's medical specialization from the popup dropdown
        const specialty = document.getElementById("specialization").value;

        // Read the doctor's email address from the popup form input box
        const email = document.getElementById("doctorEmail").value.trim();

        // Read the doctor's secret password from the popup password box
        const password = document.getElementById("doctorPassword").value;

        // Read the doctor's phone number from the popup mobile input box
        const phone = document.getElementById("doctorPhone").value.trim();

        // Find all the working hour checkboxes that the admin has checked
        const checkedBoxes = document.querySelectorAll('input[name="availability"]:checked');

        // Turn those checked boxes into a clean list of time strings (like ["09:00-10:00"])
        const availableTimes = Array.from(checkedBoxes).map(cb => cb.value);

        // Check if the admin forgot to fill in any of the required fields
        if (!name || !specialty || !email || !password || !phone) {

            // Show an alert reminding the admin to fill out everything
            alert("Please fill in all required fields.");

            // Stop here so we do not send empty data to the server
            return;

        // End of check
        }

        // Bundle all the doctor's information into a neat single package object
        const doctorData = {
            name,
            specialty,
            email,
            password,
            phone,
            availableTimes
        };

        // Get the admin's secret login badge (JWT token) saved in the browser
        const token = localStorage.getItem("token");

        // Send the new doctor package and admin badge to the server and wait for reply
        const result = await saveDoctor(doctorData, token);

        // If the server tells us the doctor was successfully saved into the database
        if (result && result.success) {

            // Show a friendly green popup alert confirming the doctor was added
            alert(result.message || "Doctor added successfully!");

            // Hide the popup form window so we can see the dashboard again
            document.getElementById("modal").style.display = "none";

            // Reload the doctor cards so the brand new doctor appears immediately
            loadDoctorCards();

        // If the server rejected the doctor (for example, email already exists)
        } else {

            // Show the exact error message from the server to the admin
            alert((result && result.message) ? result.message : "Failed to add doctor.");

        // End of server response check
        }

    // If an unexpected crash happened during the process
    } catch (error) {

        // Print the error in the developer console
        console.error("Error adding doctor:", error);

        // Show a red warning alert on screen
        alert("❌ An error occurred while adding doctor.");

    // End of try-catch block
    }

// End of adminAddDoctor function
};
