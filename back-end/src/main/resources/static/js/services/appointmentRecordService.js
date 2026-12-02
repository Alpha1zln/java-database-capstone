// appointmentRecordService.js - Service file that handles appointment bookings, updates, and doctor queries

// We borrow the central backend server address from our config file
import { API_BASE_URL } from "../config/config.js";

// We create the full web address endpoint specifically used for appointment operations
const APPOINTMENT_API = `${API_BASE_URL}/appointments`;

// This function gets all patient appointments for a specific date and doctor
export async function getAllAppointments(date, patientName, token) {

  // Wrap the request in try-catch so network issues don't crash the dashboard
  try {

    // Send a GET request with the selected date, patient search term, and doctor token
    const response = await fetch(`${APPOINTMENT_API}/${date}/${patientName}/${token}`);

    // If the server returned an error status
    if (!response.ok) {

      // Throw an error with a clear failure explanation
      throw new Error("Failed to fetch appointments");

    // End of error check
    }

    // Convert and return the server's reply as a JavaScript object
    return await response.json();

  // Catch any network or communication errors
  } catch (error) {

    // Log the error in the developer console
    console.error("Error fetching appointments:", error);

    // Return null or empty list so the dashboard handles it cleanly
    return null;

  // End of try-catch block
  }

// End of getAllAppointments function
}

// This function allows a patient to book a new appointment with a doctor
export async function bookAppointment(appointment, token) {

  // Wrap in try-catch for safe network communication
  try {

    // Send an HTTP POST request carrying the patient's token in the URL path
    const response = await fetch(`${APPOINTMENT_API}/${token}`, {

      // Specify HTTP POST method to create a new appointment record
      method: "POST",

      // Indicate that we are sending JSON data in the request
      headers: {

        // Set content type header to application/json
        "Content-Type": "application/json"

      // End of headers
      },

      // Convert the appointment details object into a JSON text string
      body: JSON.stringify(appointment)

    // End of fetch options
    });

    // Parse the server's response JSON
    const data = await response.json();

    // Return the success status and the confirmation or error message
    return {

      // True if the server responded with 200 OK
      success: response.ok,

      // Message from the server or default fallback text
      message: data.message || "Something went wrong"

    // End of return object
    };

  // Catch any unexpected connection errors
  } catch (error) {

    // Log the error in the developer console
    console.error("Error while booking appointment:", error);

    // Return a structured failure object
    return {

      // Success is false due to error
      success: false,

      // Friendly user alert message
      message: "Network error. Please try again later."

    // End of return object
    };

  // End of try-catch block
  }

// End of bookAppointment function
}

// This function updates an existing appointment (such as rescheduling or changing status)
export async function updateAppointment(appointment, token) {

  // Wrap in try-catch for safe network communication
  try {

    // Send an HTTP PUT request carrying the security token in the URL path
    const response = await fetch(`${APPOINTMENT_API}/${token}`, {

      // Specify HTTP PUT method to modify an existing record
      method: "PUT",

      // Set headers for JSON content
      headers: {

        // Set content type header to application/json
        "Content-Type": "application/json"

      // End of headers
      },

      // Convert the updated appointment object into a JSON string
      body: JSON.stringify(appointment)

    // End of fetch options
    });

    // Parse the server's reply
    const data = await response.json();

    // Return the success status and message
    return {

      // True if server updated the record successfully
      success: response.ok,

      // Server confirmation message
      message: data.message || "Something went wrong"

    // End of return object
    };

  // Catch any update failures
  } catch (error) {

    // Log the error in the developer console
    console.error("Error while updating appointment:", error);

    // Return a structured failure object
    return {

      // Success is false due to error
      success: false,

      // Friendly fallback message
      message: "Network error. Please try again later."

    // End of return object
    };

  // End of try-catch block
  }

// End of updateAppointment function
}
