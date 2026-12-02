// patientServices.js - Service file that handles all backend server communications for patients

// We borrow the central backend server address from our config file
import { API_BASE_URL } from "../config/config.js";

// We create the full web address endpoint specifically used for patient requests
const PATIENT_API = API_BASE_URL + '/patient';

// This function sends a new patient's registration form details to the server to create an account
export async function patientSignup(data) {

    // Wrap the request in try-catch so network issues do not freeze the webpage
    try {

        // Send a POST request over the internet to the patient registration endpoint
        const response = await fetch(`${PATIENT_API}`, {

            // Specify HTTP POST method to create a new patient record
            method: "POST",

            // Tell the server that our sent information is formatted as JSON text
            headers: {

                // Set content type header to application/json
                "Content-Type": "application/json"

            // End of headers
            },

            // Convert the patient's JavaScript details object into a JSON string
            body: JSON.stringify(data)

        // End of fetch options
        });

        // Convert the server's reply text into a readable JavaScript object
        const result = await response.json();

        // If the server rejected the signup or returned an error status code
        if (!response.ok) {

            // Trigger an error carrying the specific failure message from the server
            throw new Error(result.message);

        // End of error check
        }

        // Return a successful report object containing the true status and confirmation text
        return { success: response.ok, message: result.message };

    // Catch any internet disconnection or server errors
    } catch (error) {

        // Print the signup failure in the developer console logbook
        console.error("Error :: patientSignup :: ", error);

        // Return a failure report with the error message so the user can be notified
        return { success: false, message: error.message };

    // End of try-catch block
    }

// End of patientSignup function
}

// This function sends a returning patient's email and password to log them into their account
export async function patientLogin(data) {

    // Log the credentials object to the developer console for debugging
    console.log("patientLogin :: ", data);

    // Send a POST request to the patient login URL and return the raw response promise
    return await fetch(`${PATIENT_API}/login`, {

        // Specify HTTP POST method
        method: "POST",

        // Tell the server that we are sending JSON formatted data
        headers: {

            // Set content type header
            "Content-Type": "application/json"

        // End of headers
        },

        // Convert the login credentials object into a JSON string
        body: JSON.stringify(data)

    // End of fetch options
    });

// End of patientLogin function
}

// This function fetches personal details (name, id, phone) of a logged-in patient using their token
export async function getPatientData(token) {

    // Wrap in try-catch to safely handle connection interruptions
    try {

        // Send a GET request to the patient endpoint passing the secret passkey token
        const response = await fetch(`${PATIENT_API}/${token}`);

        // Convert the server's response into a readable JavaScript object
        const data = await response.json();

        // If the server confirmed the token is valid, return the patient's data object
        if (response.ok) return data.patient;

        // If the token was invalid or expired, return null
        return null;

    // Catch any unexpected network problems
    } catch (error) {

        // Log the error to the console
        console.error("Error fetching patient details:", error);

        // Return null safely so the page doesn't crash
        return null;

    // End of try-catch block
    }

// End of getPatientData function
}

// This function retrieves appointments for a specific patient, usable by both patients and doctors
export async function getPatientAppointments(id, token, user) {

    // Wrap in try-catch for safe network communication
    try {

        // Send a GET request to /patient/{id}/{token} matching our PatientController endpoint
        const response = await fetch(`${PATIENT_API}/${id}/${token}`);

        // Convert the server's response data to JSON
        const data = await response.json();

        // Print appointments to the developer console for verification
        console.log(data.appointments);

        // If the server answered successfully, return the list of appointments
        if (response.ok) {

            // Return the array of appointments
            return data.appointments;

        // End of success check
        }

        // If the request was unsuccessful, return null
        return null;

    // Catch any communication errors
    } catch (error) {

        // Log the failure in the developer console
        console.error("Error fetching patient appointments:", error);

        // Return null as a safe fallback
        return null;

    // End of try-catch block
    }

// End of getPatientAppointments function
}

// This function filters a patient's appointments based on status condition and patient name
export async function filterAppointments(condition, name, token) {

    // Wrap in try-catch to prevent page freezing
    try {

        // Send a GET request to the appointment filter endpoint with criteria and token
        const response = await fetch(`${PATIENT_API}/filter/${condition}/${name}/${token}`, {

            // Specify HTTP GET method
            method: "GET",

            // Tell the server we expect JSON data
            headers: {

                // Set content type header
                "Content-Type": "application/json"

            // End of headers
            }

        // End of fetch options
        });

        // If the server returned an OK status
        if (response.ok) {

            // Convert and return the filtered appointment results
            const data = await response.json();

            // Return the parsed data
            return data;

        // If the server returned an error status
        } else {

            // Log the error status text to the console
            console.error("Failed to fetch appointments:", response.statusText);

            // Return an empty appointments list fallback
            return { appointments: [] };

        // End of response status check
        }

    // Catch any network errors
    } catch (error) {

        // Log the error in the developer console
        console.error("Error in filterAppointments:", error);

        // Show a friendly alert to the user
        alert("Something went wrong!");

        // Return an empty appointments list fallback
        return { appointments: [] };

    // End of try-catch block
    }

// End of filterAppointments function
}
