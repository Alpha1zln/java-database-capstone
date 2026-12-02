// index.js - Service script handling Admin and Doctor login workflows and security tokens

// We borrow the openModal function to display login popup windows on screen
import { openModal } from '../components/modals.js';

// We borrow the central backend server address from our config file
import { API_BASE_URL } from '../config/config.js';

// Define the full web address endpoint for administrator login authentication
const ADMIN_API = API_BASE_URL + '/admin';

// Define the full web address endpoint for doctor login authentication
const DOCTOR_API = `${API_BASE_URL}/doctor/login`;

// We wait until the HTML page finishes drawing on screen before attaching button clicks
window.addEventListener("DOMContentLoaded", () => {

    // Locate the Admin login button on the landing page
    const adminBtn = document.getElementById("adminLogin");

    // Locate the Doctor login button on the landing page
    const doctorBtn = document.getElementById("doctorLogin");

    // If the Admin button exists on this page
    if (adminBtn) {

        // When the user clicks Admin, open the admin login popup dialog
        adminBtn.addEventListener("click", () => openModal("adminLogin"));

    // End of adminBtn check
    }

    // If the Doctor button exists on this page
    if (doctorBtn) {

        // When the user clicks Doctor, open the doctor login popup dialog
        doctorBtn.addEventListener("click", () => openModal("doctorLogin"));

    // End of doctorBtn check
    }

// End of DOMContentLoaded listener
});

// This function runs when an Administrator submits their login username and password
window.adminLoginHandler = async function() {

    // Find the username text input box inside the popup form
    const usernameInput = document.getElementById("username");

    // Find the password secret input box inside the popup form
    const passwordInput = document.getElementById("password");

    // If either input box is missing, exit safely
    if (!usernameInput || !passwordInput) return;

    // Read the entered username and strip away any accidental spaces
    const username = usernameInput.value.trim();

    // Read the entered password and strip away any accidental spaces
    const password = passwordInput.value.trim();

    // Verify that the user did not leave either field blank
    if (!username || !password) {

        // Alert the user that both fields are mandatory
        alert("Please enter both username and password.");

        // Stop login execution
        return;

    // End of empty check
    }

    // Package the credentials into a clean JavaScript object
    const admin = { username, password };

    // Wrap the network request in try-catch to safely handle connection issues
    try {

        // Send a POST request over the internet to the admin login endpoint
        const response = await fetch(ADMIN_API, {

            // Specify HTTP POST method
            method: "POST",

            // Tell the server that our payload is JSON format
            headers: { "Content-Type": "application/json" },

            // Convert the admin object into a JSON string
            body: JSON.stringify(admin)

        // End of fetch options
        });

        // Check if the server accepted the credentials (HTTP 200 OK)
        if (response.ok) {

            // Read the JSON response returned by the server
            const data = await response.json();

            // Extract the private security passkey token from the server response
            const token = data.token;

            // Save the passkey token into browser's localStorage box
            localStorage.setItem("token", token);

            // Call selectRole from render.js to redirect the admin to their dashboard
            selectRole("admin");

        // If the server rejected the username or password
        } else {

            // Show an alert warning of invalid login credentials
            alert("Invalid admin username or password.");

        // End of response status check
        }

    // Catch any internet or server errors
    } catch (error) {

        // Log the error in the developer console
        console.error("Admin login error:", error);

        // Alert the user that a server connection error occurred
        alert("Server error occurred during admin login. Please try again.");

    // End of try-catch block
    }

// End of adminLoginHandler function
};

// This function runs when a Doctor submits their login email and password
window.doctorLoginHandler = async function() {

    // Find the email text input box inside the popup form
    const emailInput = document.getElementById("email");

    // Find the password secret input box inside the popup form
    const passwordInput = document.getElementById("password");

    // If either input box is missing, exit safely
    if (!emailInput || !passwordInput) return;

    // Read the entered email and strip away any accidental spaces
    const email = emailInput.value.trim();

    // Read the entered password and strip away any accidental spaces
    const password = passwordInput.value.trim();

    // Verify that neither input was left blank
    if (!email || !password) {

        // Alert the doctor that both fields are required
        alert("Please enter both email and password.");

        // Stop login execution
        return;

    // End of empty check
    }

    // Package the credentials into a doctor credentials object
    const doctor = { email, password };

    // Wrap the network request in try-catch to safely handle network issues
    try {

        // Send a POST request over the internet to the doctor login endpoint
        const response = await fetch(DOCTOR_API, {

            // Specify HTTP POST method
            method: "POST",

            // Tell the server that our payload is JSON format
            headers: { "Content-Type": "application/json" },

            // Convert the doctor object into a JSON string
            body: JSON.stringify(doctor)

        // End of fetch options
        });

        // Check if the server accepted the doctor's credentials (HTTP 200 OK)
        if (response.ok) {

            // Read the JSON response from the server
            const data = await response.json();

            // Extract the private security passkey token from the server response
            const token = data.token;

            // Save the passkey token into browser's localStorage box
            localStorage.setItem("token", token);

            // Call selectRole from render.js to redirect the doctor to their dashboard
            selectRole("doctor");

        // If the credentials did not match any doctor in the database
        } else {

            // Show an alert warning of invalid doctor credentials
            alert("Invalid doctor email or password.");

        // End of response status check
        }

    // Catch any internet or server communication errors
    } catch (error) {

        // Log the error in the developer console
        console.error("Doctor login error:", error);

        // Alert the doctor that a server error occurred
        alert("Server error occurred during doctor login. Please try again.");

    // End of try-catch block
    }

// End of doctorLoginHandler function
};
