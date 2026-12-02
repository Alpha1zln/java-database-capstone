// util.js - Helper utility functions to manage user role in browser storage

// This function saves the user's chosen role (Admin, Doctor, or Patient) into browser memory
function setRole(role) {

  // Save the role text into browser's localStorage box under the label "userRole"
  localStorage.setItem("userRole", role);

// Close the setRole function
}

// This function reads and gives back whichever role was previously saved in browser memory
function getRole() {

  // Look inside browser's localStorage box and return the value stored under "userRole"
  return localStorage.getItem("userRole");

// Close the getRole function
}

// This function completely wipes out and forgets the saved user role from browser memory
function clearRole() {

  // Delete the "userRole" entry completely from localStorage so no old role remains
  localStorage.removeItem("userRole");

// Close the clearRole function
}
