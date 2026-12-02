

-------------------------------------------------------

# chapters details as per crsra - 


-------------------------------------------------------
-------------------------------------------------------

#  UNIT 1  - FRONTEND

-------------------------------------------------------


# CH 1 - \

🚀 Module 4: Frontend Pages & Role-Based Dashboards
📖 Unit 1 — Chapter 1: Assignment Overview & Architecture

We have set up the complete roadmap and documentation directory for Module 4 in back-end/docs_bknd/M4/ and in the project root:

📄 Impl-M4.md (Implementation Guide, Task breakdown & Data Flow)
📄 thearyM4.md (Interview theory: Thymeleaf, JWT flow, ES6 modules, and Storage comparison)


## 🗺️ System Architecture & Workflow
```
[ User in Browser ]
       │
       ▼
 1. Login (index.html)  ──>  POST /admin/login or /doctor/login  ──> [ Spring Boot Auth ]
       │                                                                    │
       │                                                             Returns JWT Token
       ▼                                                                    │
 2. Store in localStorage: { token: "eyJ...", role: "admin" } <─────────────┘
       │
       ▼
 3. Role-Based Routing
       ├── Role = "admin"  ──> Redirect to /admin/dashboard (adminDashboard.html)
       └── Role = "doctor" ──> Redirect to /doctor/dashboard (doctorDashboard.html)

```

## 📋 Overview of the 5 Tasks
Task	Scope & Files	Key Responsibilities
Task 1: Admin Controls	adminDashboard.html
adminDashboard.js	• Load & display all doctors on page open.
• Real-time name search bar.
• Availability time (AM/PM) & Specialty filters.
• Modal form to add a new doctor.
Task 2: Doctor Controls	doctorDashboard.html
doctorDashboard.js	• Display all appointments for the logged-in doctor.
• Filter appointments by patient name and by calendar date.
• View past prescription records in a popup modal.
Task 3: Modular Components	doctorCard.js
header.js
modals.js	• Reusable UI cards rendering doctor info & admin delete buttons.
• Dynamic header that detects user role from localStorage.
• Universal modal open/close controller.
Task 4: Styling & UX	adminDashboard.css
doctorDashboard.css
style.css	• Responsive grid/flexbox layout for desktop and mobile.
• Clean doctor cards, table rows, and status badges.
Task 5: Common Services	index.js
doctorServices.js
patientServices.js	• Abstract backend fetch() API calls.
• Inject Authorization: Bearer <token> in request headers.
• Robust error handling with user-friendly alerts.
💡 Key Terms in Layman Words
Thymeleaf (xmlns:th="http://www.thymeleaf.org"): A template engine that allows Java Spring Boot to dynamically supply links (th:href="@{...}"), static script paths (th:src="@{...}"), and server data before sending HTML to the browser.
localStorage: A secure, private browser storage where we store the user's login token and role. This keeps the user logged in even if they refresh the tab.
ES6 Modules (type="module"): Modern JavaScript standard allowing files to import and export functions (like getDoctors(), createDoctorCard()), keeping code organized and modular instead of having a single messy script.


🎯 Ready for the Next Step!
Please share the instructions for Chapter 2 (or Task 1) whenever you are ready, and we will begin implementing the dashboard files!


-------------------------------------------------------

## ch 3 -  Lab: Creating Frontend Pages

Estimated time: 90 minutes

Welcome to this lab on Creating Frontend Pages!

Learning objectives
After completing this lab, you will be able to:

Structure HTML ,CSS and JS files for a large frontend project
Design responsive and interactive user interfaces
Implement reusable UI components (e.g., Header, Footer, Cards)
Trigger modals and manage page-level state using vanilla JavaScript
Prerequisites
Ensure you have cloned your GitHub repo java-database-capstone.
Ensure you have generated GitHub Personal Access Token to push your work back into your GitHub repository for peer review.
This lab builds on previous labs, please ensure you have completed the previous labs before starting this lab.
Introduction
This lab is designed to help you lay the foundation of a fully functional and scalable frontend for a Clinic management system. You'll structure your HTML, CSS, and JavaScript files, and build modular components that are clean, reusable, and maintainable.

To perform the exercises given in this lab, you'll use Cloud IDE lab environment. This is where all of your development will take place.

About Cloud IDE lab
It is important to understand that the lab environment is ephemeral. It only lives for a short while and then it will be destroyed. This makes it imperative that you push all changes made to your own GitHub repository so that it can be recreated in a new lab environment any time later.

Also, this environment is shared. It is recommended not to store any personal information, usernames, passwords, or access tokens in this environment for any purpose.

Note:
1. If you haven't generated a GitHub Personal Access Token you should do so now. You will need it to push code back to your repository. It should have repo and write permissions, and set to expire in 60 days. When Git prompts you for a password in the Cloud IDE environment, use your Personal Access Token instead.
2. The environment may be recreated at any time so you may find that you have to perform the Initialize Development Environment step each time the environment is created.
3. Create a repository from the GitHub template provided for this lab in the next step.

Key terms
Component: A reusable piece of UI (header, footer, card)
Page-Specific JS: JavaScript files that control behavior specific to individual pages
Modularity: Organizing code into self-contained units
Separation of Concerns: Dividing a program into distinct sections with minimal overlap
Local Storage: Storage space of the browser


**

## Project Structure

### Here is the directory structures that display the main directories and files for the frontend:

```
app/src/main/resources
├── application.properties
├── static
│   ├── index.html
│   ├── assets
│   │   ├── css
│   │   │   ├── addPrescription.css
│   │   │   ├── adminDashboard.css
│   │   │   ├── doctorDashboard.css
│   │   │   ├── index.css
│   │   │   ├── patientDashboard.css
│   │   │   ├── style.css
│   │   │   └── updateAppointment.css
│   │   └── images
│   │       ├── addPrescriptionIcon
│   │       │   └── addPrescription.png
│   │       ├── edit
│   │       │   └── edit.png
│   │       ├── defineRole
│   │       │   └── index.png
│   │       └── logo
│   │           └── logo.png
│   ├── js
│   │   ├── components
│   │   │   ├── appointmentRow.js
│   │   │   ├── doctorCard.js
│   │   │   ├── footer.js
│   │   │   ├── header.js
│   │   │   ├── modals.js
│   │   │   ├── patientRecordRow.js
│   │   │   └── patientRows.js
│   │   ├── config
│   │   │   ├── config.js
│   │   ├── services
│   │   │   ├── appointmentRecordService.js
│   │   │   ├── doctorServices.js
│   │   │   ├── index.js
│   │   │   ├── patientServices.js
│   │   │   └── prescriptionServices.js
│   │   ├── addPrescription.js
│   │   ├── adminDashboard.js
│   │   ├── appointmentRecord.js
│   │   ├── doctorDashboard.js
│   │   ├── loggedPatient.js
│   │   ├── patientAppointment.js
│   │   ├── patientDashboard.js
│   │   ├── patientRecordServices.js
│   │   ├── render.js
│   │   ├── updateAppointment.js
│   │   └── util.js
│   └── pages
│       ├── addPrescription.html
│       ├── loggedPatientDashboard.html
│       ├── patientAppointments.html
│       ├── patientDashboard.html
│       ├── patientRecord.html
│       └── updateAppointment.html
└── templates
    ├── admin
    │   └── adminDashboard.html
    └── doctor
        └── doctorDashboard.html
```
Copied!

Wrap Toggled!
Each folder has a specific purpose:

assets/css: CSS files for styling individual pages and shared components like buttons, headers, and modals.
assets/images: Icons, logos, and illustrations used throughout the UI. Organized into folders like logo, edit, and index for easier reuse.
pages: Standalone HTML files for different user roles and screens, such as patientDashboard.html or addPrescription.html. These are dynamically updated by JavaScript.
js: JavaScript logic, broken into:
services/: API communication logic for doctors, patients, prescriptions, and appointments. Handles all fetch and CRUD operations.
components/: Reusable UI components like header.js, doctorCard.js, and modals.js to keep layout and interaction code modular.
config/: Stores shared constants and settings such as API base URLs or environment variables in config.js.
Page-specific files: Role-based scripts like adminDashboard.js, updateAppointment.js, or patientDashboard.js for handling user interaction, rendering, and calling services.
util.js: Helper functions shared across pages, such as token handling, date formatting, or alerts.
templates: Thymeleaf-based HTML templates rendered by the backend for authenticated users. Split into folders like admin/ and doctor/ to serve role-specific views.
application.properties: Central configuration file for Spring Boot that sets up server ports, database access, and environment properties.


-------------------------------------------------------

HTML Pages
1. index.html
In this step, you’ll create the initial landing page where users can choose their role in the Clinic system — Admin, Doctor, or Patient. This page sets the stage for a personalized user experience by allowing the user to select their identity, which will be used to tailor the dashboard and access permissions.

You'll include buttons for each role, and store the selected role in the browser's localStorage so it can be accessed on subsequent pages. Later, you'll also trigger login modals based on the selected role.

Let's begin by creating the HTML layout and adding placeholders for the necessary scripts and components.

HTML code
Open the index.html file app/src/main/resources/static/index.html
 Open index.html in IDE

Add the following basic HTML structure:

Use <!DOCTYPE html> and <html lang="en">.
Inside <head>, include:
<meta charset="UTF-8">

<title> for the page.

Favicon <link rel="icon" ... />.

CSS links (index.css, style.css).

Example:

1
2
   <link rel="stylesheet" href="./assets/css/index.css">
   <link rel="stylesheet" href="./assets/css/style.css">

Copied!

Wrap Toggled!
JS links for utility (util.js, render.js) with defer keyword to avoid render-blocking i.e. defer allows the browser to keep parsing and rendering the HTML while it downloads the JS. .

Example :

1
2
   <script src="./js/util.js" defer></script>
   <script src="./js/render.js" defer></script>

Copied!

Wrap Toggled!
JS links for components (header.js, footer.js).

Example :

1
2
   <script src="./js/components/header.js" defer></script>
   <script src="./js/components/footer.js" defer></script>

Copied!

Wrap Toggled!
In the <body>, add the following content inside a <main> tag:

Wrap the content inside a div with class name container <div class="container">.
Inside the container div create another <div> with class name wrapper (<div class="wrapper">) to group the sections.
Add placeholders for Header (<div id="header"></div>) and placeholder for Footer (<div id="footer"></div>).
In <main class="main-content">, create:
A heading in h2 tag : “Select Your Role”.
Buttons for each role: Admin, Doctor, Patient.
Use onclick for dynamic role selection.
Also assign unique ids to these elements for easy DOM access in JavaScript.
Add a modal that is hidden by default and appears when triggered by an event listener.

Create a hidden modal <div id="modal" class="modal"> with:
Close button (id="closeModal").
Dynamic content area (id="modal-body").
Include the JavaScript file at the end of the <body> or just before the <body> tag to ensure the DOM is fully loaded.

Use <script type="module" src="../js/services/index.js" defer></script> to include the service for role selection and modal behavior.
CSS code
Open the index.css file app/src/main/resources/static/assets/css/index.css
 Open index.css in IDE

Add the following gobal styling :

* { margin: 0; padding: 0; box-sizing: border-box; }: Resets default margins, paddings, and sets consistent box-sizing for all elements.
The body and HTML elements are styled for full height and to use the ‘Roboto’ font.
Style the main wrapper:

.wrapper sets the layout to be a flex column, ensuring the main content grows to take available space.
Heading (h2) and Buttons:

Styled for large, bold text with a specific color and font family.
Buttons are centered and styled with background color, padding, rounded corners, and hover effects to change background color.
Main Content Area:

.main-content has a background image with properties for size, position, and attachment (fixed background that doesn’t scroll).
The content is centered and aligned with the flexbox model.
Modal and Button Interactions:

Modal and button interaction styles include close button (.close), hover effects, and modal positioning.
Footer and Header Styles:

Includes .footer with layout for flexbox-based sectioning, responsive for mobile view.
.header styles logo and nav items for a clean and responsive layout.
Interactive Styles:

Buttons, inputs are styled with hover and focus effects for interactivity.
Specific styles are included for .dashboard-btn, .input-field, .select-dropdown, .checkbox-group, and more for a clean UI experience.
2. adminDashboard.html (Thyemeleaf Code)
In this section, you’ll build the main dashboard for Admin users. This page will serve as the control panel for managing doctors — allowing admins to view, add, delete, and filter doctor profiles.

The page should include a search bar, dropdown filters (by specialty or time), and a dynamic list of doctor cards. You'll also add a modal popup for adding new doctors, which will be triggered by a button click.

This layout will eventually be connected to your backend and populated using JavaScript services.

Tips:

The admin is validated first using token and userRole.
Include modal forms for adding new doctors.
HTML Code
Open the HTML File:
Open adminDashboard.html located at app/src/main/resources/templates/admin/adminDashboard.html.
 Open adminDashboard.html in IDE

Add Basic HTML Structure:

Use <!DOCTYPE html> and <html lang="en">.
In the <head> tag, include:
<meta charset="UTF-8">

A <title> for the page (Admin Dashboard)

CSS links for page-specific and global styles:

1
2
 <link rel="stylesheet" th:href="@{/assets/css/adminDashboard.css}">
 <link rel="stylesheet" th:href="@{/assets/css/style.css}">

Copied!

Wrap Toggled!
JavaScript files with defer:

Utility and rendering logic:
1
2
<script th:src="@{/js/render.js}" defer></script>
<script th:src="@{/js/util.js}" defer></script>

Copied!

Wrap Toggled!
Layout components:
1
2
<script th:src="@{/js/components/header.js}" defer></script>
<script th:src="@{/js/components/footer.js}" defer></script>

Copied!

Wrap Toggled!
Create Body Layout:

Inside the <body>, structure the layout as follows:
Wrap everything in <div class="container"> and then <div class="wrapper">.
Insert <div id="header"></div> to load the dynamic header. header.js will provide a button labeled Add Doctor with a unique ID to trigger the modal.
Create a <main class="main-content"> section containing:
A search bar using <input type="text" id="searchBar" placeholder="search by doctor name" />
A filter section with two <select> dropdowns for:
Sorting by time
Filtering by specialty
A <div id="content"></div> to dynamically inject the list of doctors.
Add <div id="footer"></div> for the dynamic footer.
Add Modal for Adding Doctor:

At the end of the <body>, add a hidden modal:
1
2
3
4
<div id="modal" class="modal">
  <span id="closeModal" class="close">&times;</span>
  <div id="modal-body"></div>
</div>

Copied!

Wrap Toggled!
Include JavaScript File:

Just before the closing </body>, include the service script for admin dashboard and doctorCard:
1
2
<script type="module" src="../js/services/adminDashboard.js" defer></script>
<script type="module" src="../js/components/doctorCard.js" defer></script>

Copied!

Wrap Toggled!
CSS Code
Open the CSS File:
Open adminDashboard.css located at app/src/main/resources/static/assets/css/adminDashboard.css.
 Open adminDashboard.css in IDE

Add Universal Styling:

Reset and base setup:
1
2
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body { height: 100%; font-family: Arial, sans-serif; }

Copied!

Wrap Toggled!
Layout and Wrappers:

Use .wrapper and .main-content to apply:
Vertical flex layout
Background image settings
Proper alignment and padding for clean layout
Interactive Elements:

Style the search bar, filter dropdowns, and the Add Doctor button:
Use .button, .adminBtn, and hover states
Rounded corners, consistent spacing, and accent colors
Modal Styling:

Ensure the modal is centered, hidden by default, and has smooth transitions
Style inputs inside the modal form with padding and focus effects
Doctor Cards and Content Area:

Use flexbox for displaying doctor cards
Ensure responsive behavior for smaller devices
3. doctorDashboard.html (Thyemeleaf Code)
Next, you’ll create the dashboard for Doctor users. This page is focused on patient management and appointment tracking.

You’ll build a clean interface that includes a table to list patient records, filters for dates or appointment status, and buttons for adding prescriptions. This layout should be easy to scan and interact with, enabling doctors to manage their workload efficiently.

HTML Code
Open the HTML File:
Open doctorDashboard.html located at app/src/main/resources/templates/doctor/doctorDashboard.html.
 Open doctorDashboard.html in IDE

HTML Structure:

Start with <!DOCTYPE html> and <html lang="en">.
In the <head>, include:
Standard meta tags and the page title "DoctorDashboard".
Favicon link.
Stylesheets: adminDashboard.css, doctorDashboard.css, style.css.
Scripts:
Utility files: render.js, util.js
Components: header.js, footer.js, patientRows.js
Services and main logic: patientServices.js, doctorDashboard.js
Body Layout:

Use <div class="container"> and wrap content inside <div class="wrapper">.
Header is injected via <div id="header"></div>.
Main dashboard includes:
Search bar (<input type="text" id="searchBar" />)
Filter section:
“Today’s Appointments” button
Date input for selecting other dates
Patient records table:
Use <table id="patientTable"> with columns: Patient ID, Name, Phone, Email, Prescription
Body of the table is populated dynamically
Footer is injected via <div id="footer"></div>
CSS Code
Open the CSS File:
Open doctorDashboard.css located at app/src/main/resources/static/assets/css/doctorDashboard.css.
 Open doctorDashboard.css in IDE

Reset & Base Styles:

Apply global reset with * { margin: 0; padding: 0; box-sizing: border-box; }
Set fonts and page height in html, body
Layout:

Use .wrapper as a vertical flex container
Space and align .main-content elements for search, filters, and the table
Search and Filter Styling:

Input and buttons are padded, rounded, and spaced
Button hover: background color shift (#015c5d → #017d7e)
Table Styling:

table: Full width, border-collapse
thead: Dark semi-transparent background
tbody tr: Alternating row colors, highlight on hover
Extras:

.prescription-btn: Add scale/brightness hover effect
.noPatientRecord: Italic, gray text when no records
Responsive Design:

Mobile-friendly layout using flexible widths
Add media queries to adjust font sizes and layout for small screens
4. patientDashboard.html (Static HTML Page)
Next, you’ll create the the Patient Dashboard — a central page where patients can browse and filter doctor profiles, and initiate appointment bookings. This layout is interactive and uses dynamic rendering to show relevant doctors based on the patient’s selected filters or search input.

You’ll also integrate modals to allow appointment booking and provide a rich UI experience using reusable components and state management in JavaScript.

HTML Code
Open the HTML File:
Open patientDashboard.html located at app/src/main/resources/static/pages/patientDashboard.html
 Open patientDashboard.html in IDE

Set Up the Head Section:
Inside the <head> tag, include:

Metadata and page title

Favicon for branding

Links to CSS files:

1
2
3
<link rel="stylesheet" href="../assets/css/adminDashboard.css" />
<link rel="stylesheet" href="../assets/css/style.css" />
<link rel="stylesheet" href="../assets/css/patientDashboard.css" />

Copied!

Wrap Toggled!
JS utility and component scripts with defer:

1
2
3
4
5
<script src="../js/render.js" defer></script>
<script src="../js/util.js" defer></script>
<script src="../js/components/header.js" defer></script>
<script src="../js/components/footer.js" defer></script>
<script type="module" src="../js/components/modals.js"></script>

Copied!

Wrap Toggled!
Create the Body Structure:
In the <body>, follow this layout:

Wrap all content inside <div class="container"> and <div class="wrapper">.

Insert the dynamic <div id="header"></div> for the role-based header.

Inside <main class="main-content">, add:

A search bar:

1
<input type="text" id="searchBar" class="searchBar" placeholder="Search Bar for custom output" />

Copied!

Wrap Toggled!
A filter section:

1
2
3
4
<div class="filter-wrapper">
  <select class="filter-select" id="filterTime">...</select>
  <select class="filter-select" id="filterSpecialty">...</select>
</div>

Copied!

Wrap Toggled!
The dropdowns allow filtering doctors by time availability (AM/PM) and specialty.

A content container for dynamically rendered doctor cards:

1
<div id="content"></div>

Copied!

Wrap Toggled!
Include <div id="footer"></div> to render the common footer.

Add the reusable modal markup:

1
2
3
4
5
6
<div id="modal" class="modal">
  <div class="modal-content">
    <span class="close" id="closeModal">&times;</span>
    <div id="modal-body"></div>
  </div>
</div>

Copied!

Wrap Toggled!
Load Page Logic:
Add a JavaScript module to handle patient-specific rendering:

1
<script type="module" src="../js/patientDashboard.js" defer></script>

Copied!

Wrap Toggled!
Also, call renderContent() on body load:

1
<body onload="renderContent()">

Copied!

Wrap Toggled!
CSS Code
Open the CSS File:
Open patientDashboard.css located at app/src/main/resources/static/assets/css/patientDashboard.css
 Open patientDashboard.css in IDE

Style the Doctor Card Actions:
Add a card-actions class to style the section where action buttons like “Book Now” appear.
Use a dark background with centered text.
Add a hover effect to slightly darken the background on mouseover for interactivity feedback.
Ripple Overlay for Visual Feedback:
Create a circular animation that expands outwards to simulate a click ripple when booking is confirmed.
Use fixed positioning so the effect appears anywhere on screen.
Make the animation smooth using CSS transitions and transform: scale(…) effects.
Bottom Pop-Up Modal for Booking:
The .modalApp class defines a container that initially slides in from the bottom of the screen.
Use fixed positioning and horizontal centering.
Apply a background color of white, subtle padding, and rounded top corners.
Add a smooth slide-in animation triggered by toggling the .active class.
Form Fields Inside Modal:
Inputs and dropdowns in the modal should:
Be centered on the page
Have uniform width (90% of container)
Include padding for usability
Be spaced vertically for visual clarity
Booking Confirmation Button:
Use a dark-colored background to match the theme.
Add padding and rounded corners for a clean, clickable look.
On hover, increase brightness slightly for user feedback using filter: brightness(1.2).


-------------------------------------------------------

Components
1. Header.js
This file defines a reusable header component that appears at the top of every page. It dynamically changes based on the user's role (admin, doctor, and patient) and login state. It improves code reusability and reduces duplication across multiple HTML files.

You'll use JavaScript to insert navigation links, role selectors, and logout buttons depending on the context of the current page.

Task:
 Open header.js in IDE

In this lab, you will build a renderHeader() function that:

Checks the current page.We don’t want to show the role-based header on the homepage

HINT :

1
2
3
4
    if (window.location.pathname.endsWith("/")) {
      localStorage.removeItem("userRole");
      localStorage.removeItem("token");
    }

Copied!

Wrap Toggled!
Looks at the user’s role and login token in localStorage ,to determine which header layout to show.

HINT :

1
2
    const role = localStorage.getItem("userRole");
    const token = localStorage.getItem("token");

Copied!

Wrap Toggled!
Add the condition to check invalid handle button.

HINT :

1
2
3
4
5
6
    if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {
      localStorage.removeItem("userRole");
      alert("Session expired or invalid login. Please log in again.");
      window.location.href = "/";
      return;
    }

Copied!

Wrap Toggled!
Injects the appropriate header HTML into the page.

HINT :

1
2
3
4
5
    if (role === "admin") {
      headerContent += `
        <button id="addDocBtn" class="adminBtn" onclick="openModal('addDoctor')">Add Doctor</button>
        <a href="#" onclick="logout()">Logout</a>`;
    }

Copied!

Wrap Toggled!
Repeat for :

doctor ➜ Show “Home” and Logout
patient ➜ Show “Login” and “Sign Up”
loggedPatient ➜ Show “Home”, “Appointments”, and Logout
Provides navigation buttons and logout functionality tailored to each user type.

HINT :

1
2
3
4
5
6
7
8
9
Start with an empty string: headerContent = ""
If role is admin  
  Add HTML string for "Add Doctor" button and Logout link
If role is doctor  
  Add "Home" button and Logout
If role is patient  
  Add Login and Signup buttons
If role is loggedPatient  
  Add Home, Appointments, and Logout

Copied!

Wrap Toggled!
Finalize Header Injection. This replaces the contents of the #header div with the generated HTML.

HINT :

1
2
    headerDiv.innerHTML = headerContent;
    attachHeaderButtonListeners();

Copied!

Wrap Toggled!
Attach Event Listeners because elements were dynamically created, you need to attach listeners after insertion.

Use document.getElementById(“someBtnId”)
Check if the element exists (in case the button is not for all roles)
Use .addEventListener(“click”, …) to attach a handler.
HINT :

1
2
3
After rendering the header  
Find buttons by ID  
Attach 'click' event listeners (e.g. to open a modal or clear storage)

Copied!

Wrap Toggled!
Implementing Logout Functionality for clearing the session and going back to the start

Remove both token and userRole from localStorage.
Redirect to homepage using window.location.href = "/".
For patient we can retain their “role” as just patient, not loggedPatient, to show login/signup again.
HINT:

1
2
3
4
5
6
7
8
Create a function called logout  
Inside it, remove token and userRole  
Redirect to homepage
Create logoutPatient function  
Remove token  
Set role back to "patient"  
Redirect to patient dashboard

Copied!

Wrap Toggled!
2. Footer.js
The footer component remains consistent across all pages and includes branding, navigation links, or any additional information you want users to see at the bottom of the screen. Unlike the header, the footer is static and doesn't change based on user role.

It improves modularity and makes layout maintenance easier by separating common footer content into a single file.

Task:
 Open footer.js in IDE

Create the Function

1
function renderFooter() {

Copied!

Wrap Toggled!
Define a reusable function named renderFooter.
Call this on every page that needs a footer.
Access the Footer Container.

1
const footer = document.getElementById("footer");

Copied!

Wrap Toggled!
This locates the DOM element <div> with id=”footer” where we want to inject our content.
Make sure each HTML page has this container present.
Inject HTML Content

1
 footer.innerHTML = `...`;

Copied!

Wrap Toggled!
Replace the contents of the footer container with an HTML template string.
This block includes branding, navigation, and legal info.
You write regular HTML tags (<footer>, <div>, <h4>,<a>) as part of the string.
- Top-level container: <footer class="footer"> wraps the whole thing.
- Branding section:
js <div class="footer-logo"> <img src="..." /> <p>© Copyright ...</p> </div> 
- Link sections divided into 3 columns:
- Company (About, Careers, Press)
- Support (Account, Help Center, Contact)
- Legals (Terms, Privacy Policy, Licensing)
Each column uses a <div class="footer-column"> with a heading and anchor tags.
Call the Function

1
renderFooter();

Copied!

Wrap Toggled!
Call this function at the bottom of your footer.js so it runs when the file loads.
We can also import and call it from each page if needed.
3. doctorCard.js
This component creates a dynamic, reusable card for displaying doctor information on the Admin and Patient dashboards. Each card can show a doctor's name, specialty, availability, and contact info, along with action buttons like "Delete" or "Book Appointment."

It improves separation of concerns by encapsulating UI rendering and interactivity in a single module.

Task:
 Open doctorCard.js in IDE

Define the Function
1
export function createDoctorCard(doctor) 

Copied!

Wrap Toggled!
Create a named export so other files can import and use this function.
Accept one argument: a doctor object containing info like name, specialty, etc.
Create the Main Card Container
1
2
3
const card = document.createElement("div");
card.classList.add("doctor-card");
 

Copied!

Wrap Toggled!
Dynamically create a <div> element.
Add a CSS class doctor-card for styling purposes.
Fetch the User’s Role
1
const role = localStorage.getItem("userRole");

Copied!

Wrap Toggled!
Read the current user’s role (admin, patient, loggedPatient) from localStorage.
You’ll use this later to decide which buttons to show.
Create Doctor Info Section
1
2
const infoDiv = document.createElement("div");
infoDiv.classList.add("doctor-info");

Copied!

Wrap Toggled!
Make a nested container to hold the doctor’s name, specialty, email, and availability.
Then add individual elements:

1
2
const name = document.createElement("h3");
name.textContent = doctor.name;

Copied!

Wrap Toggled!
Create a heading element and set the text to the doctor’s name.
Repeat similarly for:

specialization
email
availability (you can join an array with join(", ") to display multiple times)
Then append them all:

1
2
3
4
infoDiv.appendChild(name);
infoDiv.appendChild(specialization);
infoDiv.appendChild(email);
infoDiv.appendChild(availability);

Copied!

Wrap Toggled!
Create Button Container
1
2
const actionsDiv = document.createElement("div");
actionsDiv.classList.add("card-actions");

Copied!

Wrap Toggled!
A new <div> to hold buttons like “Delete” or “Book Now”.
Conditionally Add Buttons Based on Role
Admin:
1
2
3
if (role === "admin") {
  const removeBtn = document.createElement("button");
  removeBtn.textContent = "Delete";

Copied!

Wrap Toggled!
Add a delete button only for admins.
Attach an event:

1
2
3
4
5
6
removeBtn.addEventListener("click", async () => {
  // 1. Confirm deletion
  // 2. Get token from localStorage
  // 3. Call API to delete
  // 4. On success: remove the card from the DOM
});

Copied!

Wrap Toggled!
Patient (not logged in):
1
2
3
4
5
6
7
else if (role === "patient") {
  const bookNow = document.createElement("button");
  bookNow.textContent = "Book Now";
  bookNow.addEventListener("click", () => {
    alert("Patient needs to login first.");
  });
}

Copied!

Wrap Toggled!
Shows a button but alerts the user that login is required.
Logged-in Patient:
1
2
3
4
5
6
7
8
9
else if (role === "loggedPatient") {
  const bookNow = document.createElement("button");
  bookNow.textContent = "Book Now";
  bookNow.addEventListener("click", async (e) => {
    const token = localStorage.getItem("token");
    const patientData = await getPatientData(token);
    showBookingOverlay(e, doctor, patientData);
  });
}

Copied!

Wrap Toggled!
Allows real booking by calling a function from another module.
Fetches patient data first
- Final Assembly
Add all the created pieces to the card:

1
2
card.appendChild(infoDiv);
card.appendChild(actionsDiv);

Copied!

Wrap Toggled!
Return the final card:

1
return card;

Copied!

Wrap Toggled!
Notes:
This component uses helper functions imported from service files that will be implemented in the next lab:

deleteDoctor() from: /js/services/doctorServices.js
getPatientData() from: /js/services/patientServices.js

These service modules will handle API interactions and are part of the modular architecture designed for better maintainability and code reuse.

-------------------------------------------------------
Conclusion and Next Steps
Summary
In this lab, you have:

Set up your frontend project structure with HTML, CSS, and JS files
Created and styled pages for different user roles
Implemented reusable components like headers, footers, and doctor cards
Kept code modular and followed clean architecture principles
Next steps
In the next lab, you’ll focus on implementing and organizing JavaScript service files.
This includes proper API calling, error handling, and modularizing page-specific functionality by importing and using these services.
Make sure all your work is committed and pushed to GitHub
Save your work!
Before you finish this lab, make sure to add, commit, and push your updated code to your GitHub repository. You will be asked to provide your public GitHub repo URL for graded evaluation at the end of the capstone.

Follow these steps to push your changes:

Stage your changes:

1
git add .

Copied!

Wrap Toggled!

Executed!
Commit your changes with a meaningful message:

1
git commit -m "Completed front end pages for Clinic Management System"

Copied!

Wrap Toggled!

Executed!
Push your changes using your GitHub Personal Access Token:

1
git push https://<your_github_username>:<your_personal_access_token>@github.com/<your_github_username>/java-database-capstone.git

Copied!

Wrap Toggled!

Executed!
Replace <your_github_username> with your GitHub username.
Replace <your_personal_access_token> with the token you generated at the start of the lab.
Example
If your GitHub username is johnsmith and your token is ghp_ABC123xyzTOKEN, your push command would look like:

1
git push https://johnsmith:ghp_ABC123xyzTOKEN@github.com/johnsmith/java-database-capstone.git

Copied!

Wrap Toggled!

Executed!
Remember:

Always push your work after completing each lab.
Save your GitHub URL — you will need to submit it for your final project evaluation.
Author(s)
Skills Network Team
Upkar Lidder

-------------------------------------------------------
-------------------------------------------------------

# CH 5 - UNIT 1 - M4

-------------------------------------------------------

Lab: Developing Services and Utilities
cognitiveclass.ai logo

Estimated time: 90 minutes

Learning Objectives
After completing this lab, you will be able to:

Create service modules to manage API interactions
Implement role-based login logic
Load and filter data dynamically using JavaScript
Use modals and document object model (DOM) manipulation for dynamic interactions
Prerequisites
Ensure you have finished all the labs so far.
Overview
This lab demostrates how to build the user role and admin and doctor dashboard pages.

To perform the exercises given in this lab, you'll use Cloud IDE lab environment. This is where all of your development will take place.


******
-----------------------------------------------------------

Services (API/Logic Handlers)
Interact with backend APIs and improve code organization.

index.js - Role-Based Login Handling
Open the index.js file app/src/main/resources/static/js/services/index.js
 Open index.js in IDE

Import Required Modules : At the top of the file, import:
The openModal function from the modal component file ../components/modals.js.

The API_BASE_URL constant from your configuration file ../config/config.js.

Then, define two constants:

One for the Admin login endpoint (append /admin).

1
const ADMIN_API = API_BASE_URL + '/admin';

Copied!

Wrap Toggled!
One for the Doctor login endpoint (append /doctor/login).
1
const DOCTOR_API = API_BASE_URL + '/doctor/login'

Copied!

Wrap Toggled!
Setup Button Event Listeners : Use window.onload to ensure the script runs after the page is fully loaded.
Inside it:
Select the Admin and Doctor login buttons by their id attributes.
Attach click event listeners to these buttons.
1
2
3
4
5
6
7
       window.onload = function () {
          const adminBtn = document.getElementById('adminLogin');
       if (adminBtn) {
        adminBtn.addEventListener('click', () => {
          openModal('adminLogin');
        });
          }     

Copied!

Wrap Toggled!
When clicked:
The Admin button should open the Admin login modal.
The Doctor button should open the Doctor login modal.
Implement Admin Login Handler : Define an asynchronous function named adminLoginHandler and make it accessible globally.

Inside this function:
Read the values entered for username and password.
Create an admin object containing these credentials.
1
 const admin = { username, password };

Copied!

Wrap Toggled!
Use the fetch() function to make a POST request to the Admin login API.

Example

1
2
3
4
5
   fetch(YOUR_API_URL, {
   method: 'POST',
   headers: { 'Content-Type': 'application/json' },
   body: JSON.stringify(data)
 });

Copied!

Wrap Toggled!
In the request:

Set the method to POST.
Set headers to indicate JSON content.
Send the admin object as a JSON string in the body.
1
2
3
4
5
6
7
8
After receiving the response:
 - If it's successful:
   - Extract the response JSON.
   - Store the received token in `localStorage`.
   - Call a helper function `selectRole()` with `"admin"` to save the selected role.
 - If it fails, display an alert saying "Invalid credentials!".
Wrap the request in a `try-catch` block to catch and alert any unexpected errors.

Copied!

Wrap Toggled!
Implement Doctor Login Handler : Similarly, define an asynchronous function named doctorLoginHandler and make it globally accessible.

Inside this function:
Read the email and password values entered by the user.
Create a doctor object with these values.
Send a POST request to the Doctor login endpoint using fetch().
Follow the same process as the Admin handler:
On success: Store the received token in localStorage, call a helper function selectRole() with "doctor" to save the selected role.
On failure: alert the user about invalid credentials.
Handle unexpected issues using try-catch.
This script enables:
Role-based login selection via buttons.
Modal interaction to enter credentials.
Server communication for authentication.
Local storage of user roles and tokens for later use.
selectRole() function of render.js setRole in the localStorage and helps in rendering of pages.
This file should be included at the end of the body tag in your index.html using:
1
<script type="module" src="js/services/index.js" defer></script>

Copied!

Wrap Toggled!
Notes:
Make sure the modal component (openModal) is properly defined in js/components/modals.js.
Ensure that API_BASE_URL is correctly set in config.js.


****


Creating Service Modules
1. doctorServices.js
This service module is responsible for handling all API interactions related to doctor data. Instead of writing fetch() calls directly inside your dashboard pages, we organize them here for modularity, reusability, and cleaner code separation.

Open the doctorServices.js file app/src/main/resources/static/js/services/doctorServices.js

 Open doctorServices.js in IDE

Import API Base URL
Start by importing the API base URL from your configuration file ../config/config.js.

1
import { API_BASE_URL } from "../config/config.js";

Copied!

Wrap Toggled!
This ensures you’re not hardcoding URLs in multiple files — you centralize it in one place

Set Doctor API Endpoint
Define a constant for the doctor-related base endpoint.

1
const DOCTOR_API = API_BASE_URL + '/doctor'

Copied!

Wrap Toggled!
Create a Function to Get All Doctors
Build a function getDoctors() that:

Sends a GET request to the doctor endpoint.
Awaits a response from the server.
Extracts and returns the list of doctors from the response JSON.
Handles any errors using a try-catch block.
Returns an empty list ([]) if something goes wrong to avoid breaking the frontend.
This is the function your Admin dashboard and Patient dashboard will use to load all doctors and display them on the page.

Create a Function to Delete a Doctor
Build a function deleteDoctor(id, token) that:

Takes the doctor’s unique id and an authentication token (for security).
Constructs the full endpoint URL using the ID and token.
Sends a DELETE request to that endpoint.
Parses the JSON response and returns a success status and message.
Catches and handles any errors to prevent frontend crashes.
This allows an authenticated Admin to remove doctors from the system securely.

Create a Function to Save (Add) a New Doctor
This function saveDoctor(doctor , token) should:

Accept a doctor object containing all doctor details (like name, email, availability).
Also take in a token for Admin authentication.
Send a POST request with headers specifying JSON data.
Include the doctor data in the request body (converted to JSON).
Return a structured response with success and message.
Catch and log any errors to help during debugging.
It powers the “Add Doctor” modal in the Admin dashboard and saves new doctor records in the database.

Create a Function to Filter Doctors
This function filterDoctors(name ,time ,specialty):

Accepts parameters like name, time, and specialty.
Constructs a GET request URL by passing these values as route parameters.
Sends a GET request to retrieve matching doctor records.
Returns the filtered list of doctors (or an empty list if none are found).
Handles cases where no filters are applied (pass null or empty strings appropriately).
Uses error handling to alert the user if something fails.
This supports real-time search and filter features in the Admin dashboard.

Task
Always use async/await for fetch calls for better readability.
Use try-catch to gracefully handle network or server errors.
Never hardcode API URLs; instead, use a base config file.
Return consistent data formats (e.g., { success, message }) to simplify frontend logic.
Keep your service layer focused on communication logic, not UI logic.
By organizing all your doctor-related API functions in doctorServices.js, you’re:

Making your code more modular and maintainable
Avoiding repetition of fetch logic
Separating responsibilities between UI and backend logic
Preparing your app to scale with ease
2. patientServices.js
This module centralizes all API communication related to patient data. It handles sign-up, login, appointment management. Keeping this logic separated from UI code improves reusability and maintainability.

Open the patientServices.js file app/src/main/resources/static/js/services/patientServices.js

 Open patientServices.js in IDE

Import the API Base URL
Start by importing the base URL from your configuration file.

1
import { API_BASE_URL } from "../config/config.js";

Copied!

Wrap Toggled!
You’ll use this base to construct specific endpoint URLs for patient-related actions.

Set the Base Patient API Endpoint
Define a constant (e.g., PATIENT_API) that represents the base path for all patient-related requests — typically /api/patient.

1
const PATIENT_API = API_BASE_URL + '/patient'

Copied!

Wrap Toggled!
This avoids duplicating the path in multiple places and makes future updates easier.

Create a Function to Handle Patient Signup
This function patientSignup(data) will:

Accept a data object with patient details (name, email, password, etc.).
Send a POST request to the signup endpoint.
Include the patient details as JSON in the request body.
Wait for the response, extract the message, and return a structured object with success and message properties.
Handle any failures with a try-catch block and return an appropriate error message.
This function allows users to register as a patient through your frontend app.

Create a Function for Patient Login
This function patientLogin(data):

Accepts login credentials (typically email and password).
Sends a POST request to the login endpoint.
Includes headers indicating JSON content and passes the login data in the body.
Returns the full fetch response so the frontend can check status, extract token, etc.
Logging the input data can help during development (but should be removed in production).
Used during login to authenticate patients and allow secure access to dashboards or features.

Create a Function to Fetch Logged-in Patient Data
This function getPatientData(token):

Takes an authentication token (from localStorage).
Sends a GET request using this token to retrieve the patient’s details (name, id, etc.).
Returns the patient object if successful.
Handles any errors gracefully and returns null if the request fails.
Used when booking appointments or viewing patient profile information.

Create a Function to Fetch Patient Appointments
This function getPatientAppointments(id, token ,user) is a bit more dynamic:

Accepts three parameters:

id: Patient’s unique identifier
token: Authentication token
user: String indicating who’s requesting (e.g., "patient" or "doctor")
Constructs a dynamic API URL that works for both dashboards — doctor and patient.

Sends a GET request and returns the appointments array.

If unsuccessful, logs the error and returns null.

A single, shared API call supports both dashboards with role-based behavior on the backend.

Create a Function to Filter Appointments
This function filterAppointments(condition ,name ,token):

Accepts condition (like "pending" or "consulted"), name, and a token.
Sends a GET request to a filtered endpoint.
Returns the list of filtered appointments if the request is successful.
Returns an empty list if something fails, and logs errors for easier debugging.
Alerts the user if the error is unexpected.
Helps in real-time filtering and searching of appointments, improving the user experience.

Task
Use clear function names (patientSignup, getPatientAppointments) that reflect the purpose.
Wrap all async code in try-catch to handle API or network errors.
Return structured, consistent outputs from service functions (e.g., { success, message }).
Avoid repeating base URLs; build them from a central config.js.
Use comments inside each function to indicate what step is happening — especially useful for collaboration or learning teams.
By organizing all patient-related API communication in patientServices.js, you:

Keep your UI code (like in dashboards) cleaner and easier to read.
Make the app easier to debug, extend, and maintain.
Enable code reusability across different user roles.
Reduce the risk of introducing bugs by avoiding repeated logic.


********

Creating Dashboard
1. adminDashboard.js - Managing Doctors
Open the JS File:
Open adminDashboard.js located at app/src/main/resources/static/js/adminDashboard.js.
 Open adminDashboard.js in IDE

Import Required Modules : At the top of the file, import:
The openModal function from the modal component file ../components/modals.js.
The getDoctors , filterDoctors , saveDoctor functions from the doctorServices component file ./services/doctorServices.js.
The createDoctorCard function from the doctorCard component file ./components/doctorCard.js.
Event Binding :

When the admin clicks the “Add Doctor” button, it triggers openModal(‘addDoctor’)
1
2
3
    document.getElementById('addDocBtn').addEventListener('click', () => {
 openModal('addDoctor');
});

Copied!

Wrap Toggled!
Load Doctor Cards on Page Load:

Use DOMContentLoaded or window.onload to trigger loadDoctorCards() on page load.
loadDoctorCards(): Fetch all doctors and display them in the dashboard.
Calls getDoctors() to fetch doctor list from backend.
Clears existing content (innerHTML = "").
1
2
 const contentDiv = document.getElementById("content");
    contentDiv.innerHTML = ""; 

Copied!

Wrap Toggled!
Iterates through results and injects them using createDoctorCard() of './components/doctorCard.js'.
Appends each card to the contentDiv.
Implement Search and Filter Logic:

Set up event listeners on:
#searchBar
Filter dropdowns
1
2
3
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

Copied!

Wrap Toggled!
Create filterDoctorsOnChange() function:
Gathers current filter/search values
Fetches and displays filtered results using filterDoctors() from './services/doctorServices.js'.
If no match, show message “No doctors found”.
renderDoctorCards(doctors) : Utility function to render doctor cards when passed a list.

It iterates through the list passed doctors and display the cards.
Handle Add Doctor Modal:

When the “Add Doctor” button is clicked:
openModal() opens the modal
The modal form is populated with input fields for:
Name, specialty, email, password, mobile no., availability time.
Collects any checkbox values for doctor availability
On form submission:
Use adminAddDoctor() to collect data.
Verifies that a valid login token exists (to authenticate the admin).
Send a POST request using saveDoctor() from './services/doctorServices.js'
If successful, closes the modal, reloads the page or doctor list, and shows a success message and refresh the doctor list.
If failed, alerts the user with an error message.
Notes
Ensure the openModal() function is imported from ./components/modals.js.
Ensure the createDoctorCard function is imported from ./components/doctorCard.js.
Ensure the getDoctors , filterDoctors , saveDoctor function is imported from ./services/doctorServices.js'.
Use async/await for Api Call functions.
2. doctorDashboard.js – Managing Appointments
Open the JS File:
Open doctorDashboard.js located at app/src/main/resources/static/js/doctorDashboard.js.
 Open doctorDashboard.js in IDE

Import Required Modules : At the top of the file, import:
The  getAllAppointments function from the modal component file ./services/appointmentRecordService.js.
The createPatientRow  function from the doctorCard component file ./components/patientRows.js.
Initialize Global Variables:

Define and store:

A reference to the appointment table body where rows will be rendered (#patientTableBody).
selectedDate, initialized to today’s date.
token, retrieved from localStorage (used for authentication).
patientName, initialized as null, for search filtering.
Setup Search Bar Functionality:

Add an event listener to the search bar (#searchBar):

On input change, update the patientName variable.
If the search input is empty, default patientName to "null".
Call loadAppointments() to refresh the list with the filtered data.
Bind Event Listeners to Filter Controls:

“Today’s Appointments” button (#todayButton):

Resets the selectedDate to today.
Updates the date picker field to reflect today’s date.
Calls loadAppointments().
Date picker (#datePicker):

Updates the selectedDate variable when changed.
Calls loadAppointments() to fetch and display appointments for the selected date.
Define loadAppointments() Function:

This function:

Uses getAllAppointments(selectedDate, patientName, token) to fetch appointment data.

Clears existing content in the table.

If no appointments are found:

Displays a row with a “No Appointments found for today” message.
If appointments exist:

For each appointment, extract the patient’s details.
Use createPatientRow() to create a <tr> for each.
Append each row to the appointment table body.
Wrap this logic in a try-catch block:

In case of error, display a fallback error message row in the table.
Initial Render on Page Load:

When the page is loaded (DOMContentLoaded):

Call renderContent() (if used).
Call loadAppointments() to load today’s appointments by default.
Notes
The getAllAppointments() function is responsible for backend API calls based on the selected date and search term.
The createPatientRow() component is used to dynamically build each row of the appointments table.
All API calls should include the doctor’s token for authentication (retrieved from localStorage).
Always use async/await syntax when working with fetch() to ensure proper flow control and error handling.
Ensure meaningful fallback messages are shown if no appointments are found or if the API fails.
3. patientDashboard.js – Viewing & Filtering Doctors
Open the JS File:
Open patientDashboard.js located at: app/src/main/resources/static/js/patientDashboard.js
 Open patientDashboard.js in IDE

Import Required Modules
At the top of the file, import:

createDoctorCard from ./components/doctorCard.js – for rendering doctor information cards.
openModal from ./components/modals.js – for opening login/signup modals.
getDoctors, filterDoctors from ./services/doctorServices.js – for retrieving doctor data.
patientLogin, patientSignup from ./services/patientServices.js – for handling patient authentication.
Load Doctor Cards on Page Load
When the page loads:

Call loadDoctorCards() inside a DOMContentLoaded event listener.

This function:

Calls getDoctors() to fetch the list of all available doctors.
Clears any existing content inside the #content div.
Iterates over the results and renders each doctor using createDoctorCard().
Appends each card to the #content section.
1
2
3
document.addEventListener("DOMContentLoaded", () => {
  loadDoctorCards();
});

Copied!

Wrap Toggled!
Bind Modal Triggers for Login and Signup
Add event listeners on:

The Signup button (#patientSignup) → opens the patientSignup modal.
The Login button (#patientLogin) → opens the patientLogin modal.
1
2
3
4
5
6
7
8
9
document.addEventListener("DOMContentLoaded", () => {
  const btn = document.getElementById("patientSignup");
  if (btn) btn.addEventListener("click", () => openModal("patientSignup"));
});
document.addEventListener("DOMContentLoaded", () => {
  const loginBtn = document.getElementById("patientLogin");
  if (loginBtn) loginBtn.addEventListener("click", () => openModal("patientLogin"));
});

Copied!

Wrap Toggled!
Search and Filter Logic
Set up listeners for:

Search bar (#searchBar)
Availability time filter (#filterTime)
Specialty filter (#filterSpecialty)
Each change triggers filterDoctorsOnChange().

1
2
3
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

Copied!

Wrap Toggled!
filterDoctorsOnChange() Function:
Gathers values from all three filter/search inputs.
Uses filterDoctors(name, time, specialty) to fetch filtered results.
Clears the existing content.
If doctors are found, renders them using createDoctorCard().
If not, displays a fallback message.
1
2
3
4
5
6
7
function filterDoctorsOnChange() {
  ...
  filterDoctors(name, time, specialty).then(response => {
    ...
    contentDiv.innerHTML = doctors.length > 0 ? renderedCards : "<p>No doctors found with the given filters.</p>";
  });
}

Copied!

Wrap Toggled!
Render Utility
The renderDoctorCards(doctors) function is available for rendering a given list of doctors dynamically, used optionally by other modules.

Handle Patient Signup
The signupPatient() function is triggered on form submission:

Collects user inputs (name, email, password, phone, address).

Sends the data to the backend via patientSignup().

On success:

Shows an alert with a success message.
Closes the modal and reloads the page.
On failure: Shows an error message.

1
2
3
window.signupPatient = async function () {
  ...
};

Copied!

Wrap Toggled!
Handle Patient Login
The loginPatient() function is triggered on login form submission:

Captures login credentials (email, password).

Calls patientLogin() to authenticate.

On success:

Stores JWT token in localStorage.
Redirects user to loggedPatientDashboard.html.
On failure:

Shows error alert.
1
2
3
window.loginPatient = async function () {
  ...
};

Copied!

Wrap Toggled!
Notes
Ensure all modal IDs (patientSignup, patientLogin) are properly assigned in HTML.
All doctor fetching functions (getDoctors, filterDoctors) should be async/await-based for clean flow and error handling.
Use createDoctorCard() to maintain consistent UI design across dashboards.
Use fallback messages for empty search/filter results or API errors.
Save your work!
Before you finish this lab, make sure to add, commit, and push your updated code to your GitHub repository. You will be asked to provide your public GitHub repo URL for graded evaluation at the end of the capstone.

Follow these steps to push your changes:

Stage your changes:

1
git add .

Copied!

Wrap Toggled!

Executed!
Commit your changes with a meaningful message:

1
git commit -m "Completed Developing Services and Utilities"

Copied!

Wrap Toggled!

Executed!
Push your changes using your GitHub Personal Access Token:

1
git push https://<your_github_username>:<your_personal_access_token>@github.com/<your_github_username>/java-database-capstone.git

Copied!

Wrap Toggled!

Executed!
Replace <your_github_username> with your GitHub username.
Replace <your_personal_access_token> with the token you generated at the start of the lab.
Example
If your GitHub username is johnsmith and your token is ghp_ABC123xyzTOKEN, your push command would look like:

1
git push https://johnsmith:ghp_ABC123xyzTOKEN@github.com/johnsmith/java-database-capstone.git

Copied!

Wrap Toggled!

Executed!
Remember:

Always push your work after completing each lab.
Save your GitHub URL — you will need to submit it for your final project evaluation.


********


Conclusion and Next Steps
Structure the HTML to support dynamic data rendering.
Use modular JavaScript to fetch, render, and filter patient records.
Apply clean and responsive CSS to support both usability and aesthetics.
Handle real-time filtering and data updates based on date selection or user input.
Maintain separation of concerns by keeping services, rendering, and layout logic in separate files.
Next Steps
Extend Filters: Add dropdowns or checkboxes to filter patients by status ("Consulted" and "pending").
Error Handling: Display user-friendly messages when API calls fail or return unexpected data.
Mobile Optimization: Use media queries to fine-tune layouts for phones and tablets.
Add pagination or infinite scroll to handle large patient lists.
Author(s)
Skills Network Team
Upkar Lidder



-------------------------------------------------------
-------------------------------------------------------

In Module 4 (Frontend Pages & Role-Based Dashboards), you completed Unit 1 (Frontend Pages) — specifically Chapters 1, 3, and 5 (along with the Chapter 4 helper/modal files):

Unit & Chapter	Topic	Completed Files
Unit 1 — Ch 1	Assignment Overview & Architecture	Documentation & setup (Impl-M4.md, TheoryM4.md)
Unit 1 — Ch 3	Lab: Creating Frontend Pages	index.html, adminDashboard.html, doctorDashboard.html, patientDashboard.html, index.css, header.js, footer.js, doctorCard.js
Unit 1 — Helpers	Utilities & Popups	util.js, render.js, modals.js
Unit 1 — Ch 5	Lab: Developing Services and Utilities	services/index.js, doctorServices.js, patientServices.js, appointmentRecordService.js, patientRows.js, adminDashboard.js, doctorDashboard.js, patientDashboard.js

(Note: After finishing Unit 1 — Chapter 5, we moved straight into Module 5 — Unit 1: Creating REST Endpoints with Spring Boot, where we have already implemented DTOs, Repositories, Services, and Controllers!)


-------------------------------------------------------
-------------------------------------------------------


-------------------------------------------------------
-------------------------------------------------------

#  UNIT 2  - M4

-------------------------------------------------------
-------------------------------------------------------

#  CH 1 - UT 2 - M4
********************

Assignment Overview: Creating MVC for Login
Estimated time: 5 minutes

Learning objectives
Use @Controller in Spring Boot to return Thymeleaf views.
Implement token validation logic using a service class.
Introduction:
The Smart Clinic Management System requires the integration of JWT-based authentication. This will secure the login flow while following the MVC design pattern for clean and maintainable architecture.

In this phase, you'll work within the structured file system located at:

/app/src/main/resources/application.properties
app/src/main/java/com/project/back_end/mvc/DashboardController.java
Tasks:
Configure application.properties to:
Set Thymeleaf template locations.
Define static resource paths.
Disable template caching and set encoding.
Create a DashboardController that:
Is annotated with @Controller.
Contains routes for /adminDashboard/{token} and /doctorDashboard/{token}.
Validates the token and role using an autowired service.
Returns a Thymeleaf view if the token is valid; otherwise redirects to the login page.
Use Thymeleaf templates (adminDashboard.html, doctorDashboard.html) located in the templates/ directory.
Deliverables
A configured application.properties file with Thymeleaf and static resource settings.
A working DashboardController.java with role-based route handling and token validation.
Functional Thymeleaf templates are served conditionally based on the token and role.
Author(s)
IBM Skills Network Team

-------------------------------------------------------
-------------------------------------------------------


-------------------------------------------------------
-------------------------------------------------------

#  CH 2 - UT 2 - M4
********************


-------------------------------------------------------
-------------------------------------------------------




-------------------------------------------------------
-------------------------------------------------------

#  CH 3 - UT 2 - M4
********************


-------------------------------------------------------
-------------------------------------------------------




-------------------------------------------------------
-------------------------------------------------------

#  CH 4 - UT 2 - M4
********************


^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
4 - CH 4 - Lab: Creating an MVC for Login
^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^

Lab: Creating an MVC for Login


Estimated time: 45 minutes
Overview
This lab demonstrates how to use Thymeleaf with Spring Boot for rendering views after validating user roles (admin and doctor) through token-based access control. You will implement a controller that dynamically serves Thymeleaf templates based on user authentication status.
Learning objectives
By the end of this lab, you will be able to:
Explain how to use @Controller for returning Thymeleaf views.
Implement token validation logic using a Spring Boot service.
Secure routes conditionally and render different views for different roles.
Apply best practices in separating MVC logic and using @GetMapping with path variables.


*********

Key Terms
Thymeleaf: A modern server-side Java template engine used for rendering HTML views.


@Controller: A Spring annotation that marks a class as a web controller for returning views.


@GetMapping: Annotation for mapping HTTP GET requests to specific handler methods.


@PathVariable: Used to extract values from URI templates and bind them to method parameters.


Token Validation: The process of checking whether a provided authentication token is valid.


Redirect: An HTTP response that instructs the browser to navigate to a different URL.


****************

Configuring the Application
Thymeleaf configuration in application.properties
This section explains how to configure Thymeleaf and static resource handling in a Spring Boot application to support rendering HTML templates and serving static files.
Open the application.properties file
Open application.properties in IDE
Configure static resource locations
1
spring.web.resources.static-locations=classpath:/static/
This setting tells Spring Boot where to look for static assets (e.g., CSS, JS, images).
Files placed in src/main/resources/static/ will be served directly by Spring without the need for a controller.
Example: A CSS file in src/main/resources/static/css/style.css will be accessible at http://localhost:8080/css/style.css.


Set Thymeleaf template location and behavior
1
spring.thymeleaf.prefix=classpath:/templates/
Defines the base directory for Thymeleaf templates.
Spring will look for templates inside src/main/resources/templates/.
spring.thymeleaf.suffix=.html
Specifies that all Thymeleaf templates will have an .html suffix.
You can return "admin/adminDashboard" and Spring will resolve it to admin/adminDashboard.html.
spring.thymeleaf.mode=HTML
Sets the rendering mode for templates. HTML mode is most commonly used for rendering well-formed HTML5 pages.
spring.thymeleaf.cache=false

Disables caching of templates.
Useful during development to see changes immediately without restarting the app.
1
spring.thymeleaf.encoding=UTF-8
Ensures that all templates are read using UTF-8 encoding to support internationalization and special characters.
Steps summary
Static resources: Set spring.web.resources.static-locations to serve files like CSS/JS from /static/.
Templates directory: Point spring.thymeleaf.prefix to /templates/ to locate HTML files.
Template behavior: Configure suffix, mode, cache, and encoding for optimal development settings.


*************
Creating Controller
Dashboard controller
The dashboard controller handles view rendering for Thymeleaf templates after validating a token for either admin or doctor users.
Purpose: This controller serves as a gatekeeper to the Thymeleaf dashboard views (adminDashboard and doctorDashboard) by verifying access tokens for authenticated users.
Open the DashboardController.java file
Open DashboardController.java in IDE
Set up the Controller class
Annotate the class with @Controller to indicate it returns views, not JSON responses.
This class maps requests to Thymeleaf templates based on user roles and tokens.
Autowired dependencies
Autowire the required service:
Service for handling the token validation logic.
Define the adminDashboard method
Annotate with @GetMapping("/adminDashboard/{token}") to handle requests to the admin dashboard.
Accept the token as a @PathVariable.
Call validateToken(token, "admin") using the service and check if the returned map is empty:
If empty: Token is valid → return the admin/adminDashboard view.
If not empty: Redirect to login page.
Define the doctorDashboard method
Annotate with @GetMapping("/doctorDashboard/{token}") to handle doctor dashboard access.
Accept the token as a @PathVariable.
Call validateToken(token, "doctor") and apply the same logic as in the adminDashboard.
Response
Each method returns a view name (String) for Thymeleaf to resolve:
If token is valid: Returns the respective dashboard template.
If invalid: Redirects the user to the login page at http://localhost:8080.
Steps summary
Set up the controller: Annotate with @Controller.
Inject the Service: Autowire the token validation logic.
Define the view endpoints: Use @GetMapping, validate tokens, and return the appropriate dashboard view or redirect.




Save your work!
Before you finish this lab, make sure to add, commit, and push your updated code to your GitHub repository. You will be asked to provide your public GitHub repo URL for graded evaluation at the end of the capstone.
Follow these steps to push your changes:
Stage your changes:
git add .
Commit your changes with a meaningful message:
git commit -m "Setup Thymeleaf and created controller"
Push your changes using your GitHub Personal Access Token:
git push https://<your_github_username>:<your_personal_access_token>@github.com/<your_github_username>/java-database-capstone.git
Replace <your_github_username> with your GitHub username.
Replace <your_personal_access_token> with the token you generated at the start of the lab.


Example
If your GitHub username is johnsmith and your token is ghp_ABC123xyzTOKEN, your push command would look like:
git push https://johnsmith:ghp_ABC123xyzTOKEN@github.com/johnsmith/java-database-capstone.git


Remember:
Always push your work after completing each lab.
Save your GitHub URL — you will need to submit it for your final project evaluation.


************
Conclusion and Next Steps
Conclusion
In this lab, you have configured and worked with Spring Boot's integration with Thymeleaf to render dynamic views and validate user tokens for different user roles. 


By setting the appropriate properties in the application.properties file, you've ensured that static resources and Thymeleaf templates are served correctly, and the application works seamlessly during development.

Key takeaways:
How to configure Thymeleaf for rendering HTML templates.
How to serve static resources (CSS, JavaScript, etc.) from the static folder.
How to ensure efficient development through template caching and character encoding settings.
You also implemented a dashboard controller that uses token validation to render user-specific views for both admins and doctors.

Next steps
Now that you have learned the basic integration of Spring Boot and Thymeleaf, you can take the following steps to continue improving and extending your project:
Implement authentication & authorization:
Explore Spring Security to add real authentication (JWT, OAuth, etc.) to further secure your app.
Use roles and permissions to restrict access to specific resources based on user credentials.


Enhance token validation:
Build a more robust token validation system (e.g., JWT token expiration handling).
Add error handling to provide user-friendly messages when token validation fails.


Author(s)
Skills Network Team
Upkar Lidder



-------------------------------------------------------
-------------------------------------------------------




-------------------------------------------------------
-------------------------------------------------------

#  CH 5 - UT 2 - M4
********************


-------------------------------------------------------
-------------------------------------------------------

