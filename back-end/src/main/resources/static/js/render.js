// render.js - Traffic controller script that redirects users to their correct role dashboards

// This function takes the chosen role, saves it, and sends the user to the matching dashboard page
function selectRole(role) {

  // Remember this role in browser storage by calling our setRole helper function from util.js
  setRole(role);

  // Check if the browser holds a private security token proving the user successfully logged in
  const token = localStorage.getItem('token');

  // If the user picked the Admin role
  if (role === "admin") {

    // Verify that the admin actually has a valid security token passkey
    if (token) {

      // Redirect the admin to their private Thymeleaf dashboard route with the token in the URL
      window.location.href = `/adminDashboard/${token}`;

    // Close the admin token check
    }

  // If the user picked the Patient role
  } else if (role === "patient") {

    // Visitors can freely browse doctors without a token, so send them directly to the patient catalog
    window.location.href = "/pages/patientDashboard.html";

  // If the user picked the Doctor role
  } else if (role === "doctor") {

    // Verify that the doctor actually has a valid security token passkey
    if (token) {

      // Redirect the doctor to their private Thymeleaf dashboard route with the token in the URL
      window.location.href = `/doctorDashboard/${token}`;

    // Close the doctor token check
    }

  // If the user is a Patient who has already logged in with email and password
  } else if (role === "loggedPatient") {

    // Redirect the logged-in patient to their personalized dashboard with appointment booking history
    window.location.href = "/pages/loggedPatientDashboard.html";

  // Close the role condition blocks
  }

// Close the selectRole function
}

// This security guard function checks if a visitor has a valid role before allowing them into a dashboard
function renderContent() {

  // Read the currently saved role from browser storage by calling getRole from util.js
  const role = getRole();

  // If no role was found in storage, this person tried to open a dashboard without signing in
  if (!role) {

    // Kick the unauthorized visitor out and redirect them back to the front entrance landing page
    window.location.href = "/";

    // Stop executing code right now so no private dashboard data is ever shown
    return;

  // Close the no-role security check
  }

// Close the renderContent function
}
