// doctorServices.js - Service file that communicates with the backend server for all doctor operations

// We borrow the central backend server address from our config file
import { API_BASE_URL } from "../config/config.js";

// We create the full web address endpoint specifically used for doctor requests
const DOCTOR_API = `${API_BASE_URL}/doctor`;

// This function calls the server to get the list of all registered doctors
export async function getDoctors() {

    // We use try-catch so if the internet is down, the website does not crash
    try {

        // Send a GET message over the internet to ask the server for all doctors
        const response = await fetch(DOCTOR_API);

        // Convert the server's response text into readable JavaScript objects (JSON)
        const data = await response.json();

        // Return the doctors list array, or an empty list if no doctors exist yet
        return data.doctors || [];

    // If an internet or server error occurs, handle it here
    } catch (error) {

        // Print the error in the developer console logbook for troubleshooting
        console.error("Error fetching doctors:", error);

        // Return an empty list so the page continues running smoothly
        return [];

    // End of try-catch block
    }

// End of getDoctors function
}

// This function asks the server to permanently delete a doctor by their ID number
export async function deleteDoctor(id, token) {

    // Wrap the request in try-catch to safely catch any network problems
    try {

        // Send a DELETE message over the internet with the doctor ID and admin passkey
        const response = await fetch(`${DOCTOR_API}/${id}/${token}`, {

            // Specify that this is an HTTP DELETE command
            method: "DELETE"

        // End of fetch options
        });

        // Convert the server's response into a readable JavaScript object
        const result = await response.json();

        // Return whether the server succeeded (ok) and the confirmation message
        return { success: response.ok, message: result.message };

    // If an error happens during deletion, catch it here
    } catch (error) {

        // Print the deletion failure in the developer console logbook
        console.error("Error deleting doctor:", error);

        // Return a failure report with the error message
        return { success: false, message: error.message };

    // End of try-catch block
    }

// End of deleteDoctor function
}

// This function sends a new doctor's details to the server to save them in the database
export async function saveDoctor(doctor, token) {

    // Wrap in try-catch for safe network communication
    try {

        // Send a POST message containing the admin's passkey in the web address URL
        const response = await fetch(`${DOCTOR_API}/${token}`, {

            // Specify that this is an HTTP POST command to create new data
            method: "POST",

            // Tell the server that we are sending data formatted as JSON text
            headers: { "Content-Type": "application/json" },

            // Convert the doctor's JavaScript information object into a JSON string
            body: JSON.stringify(doctor)

        // End of fetch options
        });

        // Convert the server's reply into a readable JavaScript object
        const result = await response.json();

        // Return whether the doctor was successfully created and the server's message
        return { success: response.ok, message: result.message };

    // If saving the doctor failed due to a network or server issue
    } catch (error) {

        // Log the error in the developer console
        console.error("Error saving doctor:", error);

        // Return a failure report with the error text
        return { success: false, message: error.message };

    // End of try-catch block
    }

// End of saveDoctor function
}

// This function asks the server to search and filter doctors by name, shift time, and specialty
export async function filterDoctors(name, time, specialty) {

    // Wrap the filter search in try-catch to prevent unexpected crashes
    try {

        // If a doctor name was typed, use it; otherwise send "null" to mean any name
        const n = name && name.trim().length > 0 ? encodeURIComponent(name.trim()) : "null";

        // If a time shift was chosen (AM or PM), use it; otherwise send "null" to mean any time
        const t = time && time.length > 0 ? encodeURIComponent(time) : "null";

        // If a medical specialty was chosen, use it; otherwise send "null" to mean any specialty
        const s = specialty && specialty.length > 0 ? encodeURIComponent(specialty) : "null";

        // Send a GET request to the server's filter endpoint with all three search options
        const response = await fetch(`${DOCTOR_API}/filter/${n}/${t}/${s}`);

        // Read the filtered list of matching doctors returned by the server
        const data = await response.json();

        // Return the array of matching doctors, or an empty list if none match
        return data.doctors || [];

    // Catch any search or connection errors
    } catch (error) {

        // Log the search error in the developer console
        console.error("Error filtering doctors:", error);

        // Return an empty list so the page does not freeze
        return [];

    // End of try-catch block
    }

// End of filterDoctors function
}
