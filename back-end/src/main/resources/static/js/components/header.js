// header.js - Reusable navigation header component for all user roles

// This function checks who is logged in and builds the correct navigation bar on top of the page
function renderHeader() {

  // We look inside the webpage to find the empty box reserved for the top header
  const headerDiv = document.getElementById("header");

  // If this page does not have a header box, we stop right here so no errors occur
  if (!headerDiv) {
    return;
  }

  // If the user is currently on the home landing page, we clear old logins and show only the logo
  if (window.location.pathname.endsWith("/") || window.location.pathname.endsWith("/index.html")) {

    // Remove any previously saved role from browser storage to start completely fresh
    localStorage.removeItem("userRole");

    // Remove any previously saved security token from browser storage
    localStorage.removeItem("token");

    // Insert a simple clickable header that shows the clinic logo and title and takes you home
    headerDiv.innerHTML = `
      <header class="header">
        <a href="/" class="logo-section logo-link" title="Go to Home Page">
          <img src="../assets/images/logo/logo.png" onerror="this.onerror=null;this.src='./assets/images/logo/logo.png';" alt="Hospital CRM Logo" class="logo-img">
          <span class="logo-title">Hospital CMS</span>
        </a>
      </header>`;

    // Stop further checks since the homepage does not require navigation buttons
    return;
  }

  // Read which role the user currently has (like 'admin', 'doctor', 'patient', or 'loggedPatient')
  const role = localStorage.getItem("userRole");

  // Read the security passkey token that proves the user is officially logged in
  const token = localStorage.getItem("token");

  // If someone claims to be a doctor, admin, or logged patient but has no valid token, deny access
  if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {

    // Delete the invalid user role from browser storage
    localStorage.removeItem("userRole");

    // Show a polite alert popup warning the user that their login session has expired
    alert("Session expired or invalid login. Please log in again.");

    // Redirect the visitor back to the starting role selection page to sign in properly
    window.location.href = "/";

    // Stop execution immediately
    return;
  }

  // Start building the header HTML with a clickable clinic logo going home and an open nav container
  let headerContent = `
    <header class="header">
      <a href="/" class="logo-section logo-link" title="Go to Home Page">
        <img src="../assets/images/logo/logo.png" onerror="this.onerror=null;this.src='./assets/images/logo/logo.png';" alt="Hospital CRM Logo" class="logo-img">
        <span class="logo-title">Hospital CMS</span>
      </a>
      <nav>`;

  // If the logged-in user is an Admin, give them an 'Add Doctor' button and a 'Logout' link
  if (role === "admin") {
    headerContent += `
      <button id="addDocBtn" class="adminBtn" onclick="openModal('addDoctor')">Add Doctor</button>
      <a href="#" onclick="logout()">Logout</a>`;

  // If the logged-in user is a Doctor, give them a 'Home' button and a 'Logout' link
  } else if (role === "doctor") {
    headerContent += `
      <button class="adminBtn" onclick="selectRole('doctor')">Home</button>
      <a href="#" onclick="logout()">Logout</a>`;

  // If the user is a visiting Patient who has not logged in yet, show 'Login' and 'Sign Up' buttons
  } else if (role === "patient") {
    headerContent += `
      <button id="patientLogin" class="adminBtn">Login</button>
      <button id="patientSignup" class="adminBtn">Sign Up</button>`;

  // If the patient is successfully logged in, show 'Home', 'Appointments', and 'Logout'
  } else if (role === "loggedPatient") {
    headerContent += `
      <button id="home" class="adminBtn" onclick="window.location.href='/pages/loggedPatientDashboard.html'">Home</button>
      <button id="patientAppointments" class="adminBtn" onclick="window.location.href='/pages/patientAppointments.html'">Appointments</button>
      <a href="#" onclick="logoutPatient()">Logout</a>`;
  }

  // Close the navigation tag and the header tag
  headerContent += `
      </nav>
    </header>`;

  // Inject the completed header HTML into the page's header placeholder box
  headerDiv.innerHTML = headerContent;

  // Attach click actions to any newly created buttons like patient login or signup
  attachHeaderButtonListeners();
}

// This helper function adds click listeners to patient login and signup buttons in the header
function attachHeaderButtonListeners() {

  // Locate the patient login button in the header if it exists
  const patientLoginBtn = document.getElementById("patientLogin");

  // If the patient login button is present on this page, connect its click event
  if (patientLoginBtn) {

    // When clicked, open the popup window for patient login credentials
    patientLoginBtn.addEventListener("click", () => {
      if (typeof openModal === "function") {
        openModal("patientLogin");
      } else if (window.openModal) {
        window.openModal("patientLogin");
      }
    });
  }

  // Locate the patient signup button in the header if it exists
  const patientSignupBtn = document.getElementById("patientSignup");

  // If the patient signup button is present on this page, connect its click event
  if (patientSignupBtn) {

    // When clicked, open the popup window for registering a new patient account
    patientSignupBtn.addEventListener("click", () => {
      if (typeof openModal === "function") {
        openModal("patientSignup");
      } else if (window.openModal) {
        window.openModal("patientSignup");
      }
    });
  }
}

// This function completely logs out an admin or doctor by wiping tokens and redirecting to root
function logout() {

  // Erase the security token from browser storage
  localStorage.removeItem("token");

  // Erase the user role from browser storage
  localStorage.removeItem("userRole");

  // Send the user back to the home landing page
  window.location.href = "/";
}

// This function logs out a patient, keeping their role as general patient so they can browse doctors
function logoutPatient() {

  // Erase the patient's private security token
  localStorage.removeItem("token");

  // Set the role back to public 'patient' so they still see doctors but with login/signup buttons
  localStorage.setItem("userRole", "patient");

  // Redirect the user back to the public patient dashboard page
  window.location.href = "/pages/patientDashboard.html";
}

// Make the render and logout functions available anywhere in the browser window
window.renderHeader = renderHeader;
window.logout = logout;
window.logoutPatient = logoutPatient;

// Immediately execute the renderHeader function to build the header as soon as the script loads
renderHeader();
