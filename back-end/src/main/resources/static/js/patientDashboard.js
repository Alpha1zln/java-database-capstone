// patientDashboard.js - The brain of the Patient Dashboard that controls doctor searching, filtering, and logins

// We borrow getDoctors and filterDoctors to fetch and filter doctors from our backend database
import { getDoctors, filterDoctors } from './services/doctorServices.js';

// We borrow openModal to show popup dialogs when patients click Login or Sign Up
import { openModal } from './components/modals.js';

// We borrow createDoctorCard to build visual cards displaying doctor profiles and booking buttons
import { createDoctorCard } from './components/doctorCard.js';

// We borrow patientSignup and patientLogin to send patient accounts and credentials to the backend
import { patientSignup, patientLogin } from './services/patientServices.js';

// Wait until the webpage finishes drawing all HTML elements before running our startup code
document.addEventListener("DOMContentLoaded", () => {

  // Immediately fetch and display all available doctors as soon as the page opens
  loadDoctorCards();

// End of DOMContentLoaded listener for doctor cards
});

// Listen for the page load to connect the patient signup button
document.addEventListener("DOMContentLoaded", () => {

  // Locate the Sign Up button in the top navigation header
  const btn = document.getElementById("patientSignup");

  // If the Sign Up button exists on this page
  if (btn) {

    // When clicked, open the Patient Signup registration modal form
    btn.addEventListener("click", () => openModal("patientSignup"));

  // End of button check
  }

// End of DOMContentLoaded listener for signup button
});

// Listen for the page load to connect the patient login button
document.addEventListener("DOMContentLoaded", () => {

  // Locate the Login button in the top navigation header
  const loginBtn = document.getElementById("patientLogin");

  // If the Login button exists on this page
  if (loginBtn) {

    // When clicked, open the Patient Login modal form
    loginBtn.addEventListener("click", () => {

      // Open the patient login popup box
      openModal("patientLogin");

    // End of click listener
    });

  // End of loginBtn check
  }

// End of DOMContentLoaded listener for login button
});

// This function calls the server to get all doctors and displays their cards on the page
function loadDoctorCards() {

  // Ask our doctor service to fetch the list of all registered doctors
  getDoctors()

    // When the server successfully answers with the doctors array
    .then(doctors => {

      // Find the main content area where doctor cards should be mounted
      const contentDiv = document.getElementById("content");

      // Clear away any old cards or text before adding the new ones
      contentDiv.innerHTML = "";

      // Loop through each doctor in the returned list
      doctors.forEach(doctor => {

        // Build a visual card element for this doctor
        const card = createDoctorCard(doctor);

        // Append the doctor card into our webpage container
        contentDiv.appendChild(card);

      // End of doctors loop
      });

    // End of then callback
    })

    // Catch any connection errors if the server is unreachable
    .catch(error => {

      // Log the error in the developer console
      console.error("Failed to load doctors:", error);

    // End of catch callback
    });

// End of loadDoctorCards function
}

// Listen for when the patient types in the doctor name search bar
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);

// Listen for when the patient changes the shift time dropdown (AM or PM)
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);

// Listen for when the patient changes the medical specialty dropdown (Cardiologist, etc.)
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

// This function reads all three filter inputs and refreshes the doctor cards to match
function filterDoctorsOnChange() {

  // Read the typed text in the search input and remove accidental blank spaces
  const searchBar = document.getElementById("searchBar").value.trim();

  // Read the selected value from the time shift filter dropdown
  const filterTime = document.getElementById("filterTime").value;

  // Read the selected value from the medical specialty filter dropdown
  const filterSpecialty = document.getElementById("filterSpecialty").value;

  // If a name was typed, use it; otherwise pass null so the server searches all names
  const name = searchBar.length > 0 ? searchBar : null;

  // If a time shift was chosen, use it; otherwise pass null so the server searches all shifts
  const time = filterTime.length > 0 ? filterTime : null;

  // If a specialty was chosen, use it; otherwise pass null so the server searches all specialties
  const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

  // Call the filterDoctors API passing the name, time, and specialty search parameters
  filterDoctors(name, time, specialty)

    // When the server returns the filtered list of doctors
    .then(response => {

      // Handle response whether returned as a direct array or as an object with .doctors
      const doctors = Array.isArray(response) ? response : (response.doctors || []);

      // Find the card container on our webpage
      const contentDiv = document.getElementById("content");

      // Clear the container
      contentDiv.innerHTML = "";

      // If one or more matching doctors were found
      if (doctors.length > 0) {

        // Loop through each matching doctor
        doctors.forEach(doctor => {

          // Build a visual card for this matching doctor
          const card = createDoctorCard(doctor);

          // Append the card into the content area
          contentDiv.appendChild(card);

        // End of matching doctors loop
        });

      // If no doctors matched the search criteria
      } else {

        // Display a friendly message explaining that no doctors matched the search filters
        contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";

      // End of doctors count check
      }

    // End of then callback
    })

    // Catch any search filtering errors
    .catch(error => {

      // Log the error in the developer console
      console.error("Failed to filter doctors:", error);

      // Alert the patient that an error occurred while filtering
      alert("❌ An error occurred while filtering doctors.");

    // End of catch callback
    });

// End of filterDoctorsOnChange function
}

// This function handles patient account registration when submitting the signup popup form
window.signupPatient = async function () {

  // Wrap the signup flow in try-catch to handle network problems gracefully
  try {

    // Read the patient's full name from the input field
    const name = document.getElementById("name").value;

    // Read the patient's email address from the input field
    const email = document.getElementById("email").value;

    // Read the patient's secret password from the input field
    const password = document.getElementById("password").value;

    // Read the patient's phone number from the input field
    const phone = document.getElementById("phone").value;

    // Read the patient's home address from the input field
    const address = document.getElementById("address").value;

    // Package all registration details into a data object
    const data = { name, email, password, phone, address };

    // Send the registration data to the backend server via patientSignup
    const { success, message } = await patientSignup(data);

    // If the account was created successfully
    if (success) {

      // Show a success alert to the patient
      alert(message);

      // Hide the popup modal window
      document.getElementById("modal").style.display = "none";

      // Reload the webpage to refresh the state
      window.location.reload();

    // If registration failed
    } else {

      // Alert the patient with the error message returned by the server
      alert(message);

    // End of success check
    }

  // Catch any unexpected exceptions
  } catch (error) {

    // Log the error in the developer console
    console.error("Signup failed:", error);

    // Alert the patient that an error occurred during signup
    alert("❌ An error occurred while signing up.");

  // End of try-catch block
  }

// End of signupPatient function
};

// This function handles patient authentication when submitting the login popup form
window.loginPatient = async function () {

  // Wrap the login flow in try-catch to handle network problems gracefully
  try {

    // Read the entered email address from the login input field
    const email = document.getElementById("email").value;

    // Read the entered password from the login input field
    const password = document.getElementById("password").value;

    // Package email and password into a credentials object
    const data = { email, password };

    // Send the credentials to the backend server via patientLogin
    const response = await patientLogin(data);

    // If the server confirmed the credentials are correct (HTTP 200 OK)
    if (response.ok) {

      // Parse the JSON data containing the security passkey token
      const result = await response.json();

      // Change the user's role to loggedPatient in local storage
      selectRole('loggedPatient');

      // Save the secret passkey token into the browser's localStorage
      localStorage.setItem('token', result.token);

      // Redirect the authenticated patient to their personal dashboard
      window.location.href = '/pages/loggedPatientDashboard.html';

    // If the credentials were wrong or not found
    } else {

      // Show an alert warning of invalid login credentials
      alert('❌ Invalid credentials!');

    // End of response status check
    }

  // Catch any unexpected login exceptions
  } catch (error) {

    // Alert the user that login failed
    alert("❌ Failed to Login: " + error);

    // Log the error in the developer console
    console.log("Error :: loginPatient :: ", error);

  // End of try-catch block
  }

// End of loginPatient function
};
