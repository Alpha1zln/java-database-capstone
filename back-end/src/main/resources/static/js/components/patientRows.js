// patientRows.js - Component that builds table rows for patient appointments on the Doctor Dashboard

// This exported function takes patient details, appointment ID, and doctor ID to create a table row
export function createPatientRow(patient, appointmentId, doctorId) {

  // Create a brand new table row element (tr)
  const tr = document.createElement("tr");

  // Log the doctor ID to the developer console for debugging purposes
  console.log("CreatePatientRow :: ", doctorId);

  // Fill the table row with the patient's ID, Name, Phone, Email, and a clickable prescription icon
  tr.innerHTML = `
      <td class="patient-id">${patient.id}</td>
      <td>${patient.name}</td>
      <td>${patient.phone}</td>
      <td>${patient.email}</td>
      <td><img src="../assets/images/addPrescriptionIcon/addPrescription.png" alt="addPrescriptionIcon" class="prescription-btn" data-id="${patient.id}"></img></td>
    `;

  // Attach a click listener to the patient ID cell so the doctor can view their full medical history
  tr.querySelector(".patient-id").addEventListener("click", () => {

    // Navigate the doctor to the patient's medical records page
    window.location.href = `/pages/patientRecord.html?id=${patient.id}&doctorId=${doctorId}`;

  // End of patient-id click listener
  });

  // Attach a click listener to the prescription icon so the doctor can prescribe medicines
  tr.querySelector(".prescription-btn").addEventListener("click", () => {

    // Navigate the doctor to the prescription writing form for this appointment
    window.location.href = `/pages/addPrescription.html?appointmentId=${appointmentId}&patientName=${patient.name}`;

  // End of prescription-btn click listener
  });

  // Return the fully constructed and interactive table row to be added to the appointments table
  return tr;

// End of createPatientRow function
}
