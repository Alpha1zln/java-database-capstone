// modals.js - Reusable popup window system that displays forms for login, signup, and adding doctors

// This exported function receives a form type name and opens the correct popup window on screen
export function openModal(type) {

  // Create an empty text variable to hold the HTML form code that will be injected into the popup
  let modalContent = '';

  // Check if the user requested the 'addDoctor' popup form (used by Admins)
  if (type === 'addDoctor') {

    // Build the complete HTML form for adding a new doctor to the clinic system
    modalContent = `
         <h2>Add Doctor</h2>
         <input type="text" id="doctorName" placeholder="Doctor Name" class="input-field">
         <select id="specialization" class="input-field select-dropdown">
             <option value="">Specialization</option>
             <option value="Cardiologist">Cardiologist</option>
             <option value="Dermatologist">Dermatologist</option>
             <option value="Neurologist">Neurologist</option>
             <option value="Pediatrician">Pediatrician</option>
             <option value="Orthopedist">Orthopedist</option>
             <option value="Gynecologist">Gynecologist</option>
             <option value="Psychiatrist">Psychiatrist</option>
             <option value="Dentist">Dentist</option>
             <option value="Ophthalmologist">Ophthalmologist</option>
             <option value="ENT Specialist">ENT Specialist</option>
             <option value="Urologist">Urologist</option>
             <option value="Oncologist">Oncologist</option>
             <option value="Gastroenterologist">Gastroenterologist</option>
             <option value="General Physician">General Physician</option>
         </select>
         <input type="email" id="doctorEmail" placeholder="Email" class="input-field">
         <input type="password" id="doctorPassword" placeholder="Password (min 6 characters)" class="input-field">
         <input type="text" id="doctorPhone" placeholder="Mobile No. (10 digits)" class="input-field">
         <div class="availability-container">
           <label class="availabilityLabel">Select Availability:</label>
           <div class="checkbox-group">
               <label><input type="checkbox" name="availability" value="09:00-10:00"> 9:00 AM - 10:00 AM</label>
               <label><input type="checkbox" name="availability" value="10:00-11:00"> 10:00 AM - 11:00 AM</label>
               <label><input type="checkbox" name="availability" value="11:00-12:00"> 11:00 AM - 12:00 PM</label>
               <label><input type="checkbox" name="availability" value="14:00-15:00"> 2:00 PM - 3:00 PM</label>
               <label><input type="checkbox" name="availability" value="15:00-16:00"> 3:00 PM - 4:00 PM</label>
           </div>
         </div>
         <button class="dashboard-btn" id="saveDoctorBtn">Save</button>
       `;

  // Check if the user requested the 'patientLogin' popup form (used by Patients)
  } else if (type === 'patientLogin') {

    // Build the HTML form for returning patients to sign in with email and password
    modalContent = `
         <h2>Patient Login</h2>
         <input type="text" id="email" placeholder="Email" class="input-field">
         <input type="password" id="password" placeholder="Password" class="input-field">
         <button class="dashboard-btn" id="loginBtn">Login</button>
       `;

  // Check if the user requested the 'patientSignup' popup form (used by new Patients)
  } else if (type === "patientSignup") {

    // Build the HTML form for new patients to create an account with full contact information
    modalContent = `
       <h2>Patient Signup</h2>
       <input type="text" id="name" placeholder="Name" class="input-field">
       <input type="email" id="email" placeholder="Email" class="input-field">
       <input type="password" id="password" placeholder="Password" class="input-field">
       <input type="text" id="phone" placeholder="Phone" class="input-field">
       <input type="text" id="address" placeholder="Address" class="input-field">
       <button class="dashboard-btn" id="signupBtn">Signup</button>
     `;

  // Check if the user requested the 'adminLogin' popup form (used by Clinic Administrators)
  } else if (type === 'adminLogin') {

    // Build the HTML form for administrators to log in using their username and password
    modalContent = `
         <h2>Admin Login</h2>
         <input type="text" id="username" name="username" placeholder="Username" class="input-field">
         <input type="password" id="password" name="password" placeholder="Password" class="input-field">
         <button class="dashboard-btn" id="adminLoginBtn">Login</button>
       `;

  // Check if the user requested the 'doctorLogin' popup form (used by Clinic Doctors)
  } else if (type === 'doctorLogin') {

    // Build the HTML form for doctors to log in using their email address and password
    modalContent = `
         <h2>Doctor Login</h2>
         <input type="text" id="email" placeholder="Email" class="input-field">
         <input type="password" id="password" placeholder="Password" class="input-field">
         <button class="dashboard-btn" id="doctorLoginBtn">Login</button>
       `;

  // Close the form type selection checks
  }

  // Insert our newly generated HTML form into the popup window's inner body container
  document.getElementById('modal-body').innerHTML = modalContent;

  // Make the entire modal popup visible on the screen by setting its CSS display to 'block'
  document.getElementById('modal').style.display = 'block';

  // Attach a click listener to the close button 'X' so clicking it hides the popup window
  document.getElementById('closeModal').onclick = () => {

    // Hide the modal popup from view by setting its CSS display back to 'none'
    document.getElementById('modal').style.display = 'none';

  // Close the closeModal onclick arrow function
  };

  // If this popup was opened for patient signup, connect the signup button to our signup function
  if (type === "patientSignup") {

    // Attach click listener to call signupPatient when patient clicks the Signup button
    document.getElementById("signupBtn").addEventListener("click", signupPatient);

  // Close the patientSignup check
  }

  // If this popup was opened for patient login, connect the login button to our login function
  if (type === "patientLogin") {

    // Attach click listener to call loginPatient when patient clicks the Login button
    document.getElementById("loginBtn").addEventListener("click", loginPatient);

  // Close the patientLogin check
  }

  // If this popup was opened for adding a doctor, connect the save button to our admin save function
  if (type === 'addDoctor') {

    // Attach click listener to call adminAddDoctor when admin clicks the Save button
    document.getElementById('saveDoctorBtn').addEventListener('click', adminAddDoctor);

  // Close the addDoctor check
  }

  // If this popup was opened for admin login, connect the login button to our admin handler function
  if (type === 'adminLogin') {

    // Attach click listener to call adminLoginHandler when admin clicks the Login button
    document.getElementById('adminLoginBtn').addEventListener('click', adminLoginHandler);

  // Close the adminLogin check
  }

  // If this popup was opened for doctor login, connect the login button to our doctor handler function
  if (type === 'doctorLogin') {

    // Attach click listener to call doctorLoginHandler when doctor clicks the Login button
    document.getElementById('doctorLoginBtn').addEventListener('click', doctorLoginHandler);

  // Close the doctorLogin check
  }

// Close the openModal function
}

// Make openModal globally accessible so HTML onclick="..." buttons (like Add Doctor in header.js) can call it
window.openModal = openModal;
