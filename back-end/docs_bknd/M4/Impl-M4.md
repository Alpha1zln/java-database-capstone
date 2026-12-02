# Module 4 — Frontend Pages & Role-Based Dashboards

## 📋 Unit 1: Frontend Pages
### Chapter 3: Lab: Creating Frontend Pages

---

## 🎯 1. Overview & Learning Objectives
Chapter 3 focuses on laying the foundation of a fully functional, scalable, and responsive frontend for the **Smart Clinic Management System (CMS)**:
1. **Structure HTML, CSS, and JS files** for a large, modular enterprise web project.
2. **Design responsive and interactive user interfaces** for Admins, Doctors, and Patients.
3. **Implement reusable UI components** (`header.js`, `footer.js`, `doctorCard.js`).
4. **Trigger modals and manage page-level state** using vanilla JavaScript and `localStorage`.
5. **Decouple view shells from business logic** by separating HTML templates, styling sheets, API service clients, and interactive components.

---

## 🗺️ 2. Architectural Blueprint & Data Flow

```mermaid
flowchart TD
    User([User in Browser]) -->|1. Opens / or index.html| IndexHTML[Landing Page: index.html]
    IndexHTML -->|Click Role Button| RoleChoice{Role Selector}
    
    RoleChoice -->|Admin| AdminModal[Admin Login Modal]
    RoleChoice -->|Doctor| DoctorModal[Doctor Login Modal]
    RoleChoice -->|Patient| PatientRedirect[Direct to /pages/patientDashboard.html]
    
    AdminModal -->|POST /admin/login| SpringAuth[Spring Boot Auth Controller]
    DoctorModal -->|POST /doctor/login| SpringAuth
    
    SpringAuth -->|JWT Token| StoreLocal[(Browser localStorage: token + userRole)]
    
    StoreLocal --> Router{render.js Routing}
    Router -->|Admin| AdminDash[Thymeleaf: adminDashboard.html]
    Router -->|Doctor| DoctorDash[Thymeleaf: doctorDashboard.html]
    Router -->|Patient| PatientDash[Static: patientDashboard.html]
    
    subgraph Shared Components
        Header[header.js: Dynamic Role Nav]
        Footer[footer.js: 3-Column Footer]
        DoctorCard[doctorCard.js: Dynamic Profile Card]
        Modals[modals.js: Popups & Forms]
    end
    
    AdminDash -.-> Header
    AdminDash -.-> Footer
    AdminDash -.-> DoctorCard
    DoctorDash -.-> Header
    DoctorDash -.-> Footer
    PatientDash -.-> Header
    PatientDash -.-> Footer
    PatientDash -.-> DoctorCard
```

---

## 📁 3. File System & Component Map

| Layer | File Path | Purpose |
| :--- | :--- | :--- |
| **Landing Page** | `static/index.html` | Role selection landing page (Admin, Doctor, Patient) with modal popups |
| **Thymeleaf Templates** | `templates/admin/adminDashboard.html` | Admin UI shell: Doctor search, filters, doctor cards container, add-doctor modal |
| | `templates/doctor/doctorDashboard.html` | Doctor UI shell: Appointment list, patient search, date picker, prescription modal |
| **Static HTML Pages** | `static/pages/patientDashboard.html` | Patient UI: Live doctor search, specialty filter, time filter, appointment booking modal |
| **UI Components** | `static/js/components/header.js` | Role-aware dynamic navigation bar (Home, Login, Signup, Add Doctor, Logout) |
| | `static/js/components/footer.js` | Reusable 3-column footer with logo, copyright, Company, Support, and Legals links |
| | `static/js/components/doctorCard.js` | Dynamic doctor profile card with role-specific actions (Delete for Admin, Book for Patient) |
| | `static/js/components/modals.js` | Universal modal manager for forms, logins, signups, and alerts |
| **Page Controllers (JS)** | `static/js/adminDashboard.js` | Admin dashboard event handling, live filtering, and doctor creation |
| | `static/js/doctorDashboard.js` | Doctor appointments display, date filtering, and prescription viewer |
| | `static/js/patientDashboard.js` | Patient search, specialty/time filtering, and booking flow |
| **Service Layer (API Calls)** | `static/js/services/index.js` | Auth handling, JWT token persistence, role redirection |
| | `static/js/services/doctorServices.js` | Doctor CRUD (`getDoctors`, `saveDoctor`, `deleteDoctor`, `filterDoctors`) |
| | `static/js/services/patientServices.js` | Patient authentication and appointment scheduling |
| **Stylesheets** | `static/assets/css/index.css` | Landing page styling, hero background image, centered role buttons |
| | `static/assets/css/adminDashboard.css` | Admin and patient dashboard grids, cards, search bars, filter toolbars |
| | `static/assets/css/doctorDashboard.css` | Appointment table styles, date pickers, prescription action buttons |
| | `static/assets/css/patientDashboard.css` | Patient booking modal overlay, animated ripples, action buttons |
| | `static/assets/css/style.css` | Global styles: header, footer, modal backdrops, typography, form inputs |

---

## 💡 4. Deep-Dive Explanations (Layman, Simple Tech, Interview)

### 🔹 1. Role Selection Landing Page (`index.html` & `index.css`)
* **🛋️ Layman Language:**
  * Think of `index.html` like the grand front entrance of a multi-specialty hospital. Outside the hospital doors, there are three clear entry gates marked **Admin**, **Doctor**, and **Patient**. If you walk up to the Admin or Doctor gates, a security desk pops up asking for your badge and password. If you walk up to the Patient gate, the doors swing open immediately so you can look at the directory of doctors inside.
* **💻 Simple Tech Language:**
  * The root entry point of the application. It imports `index.css` and `style.css` for styling, and loads deferred utility scripts (`util.js`, `render.js`, `header.js`, `footer.js`). It presents three role buttons: Admin and Doctor buttons trigger `openModal()` to show login credential dialogs, while the Patient button calls `selectRole('patient')` to set `userRole` in `localStorage` and navigate directly to `/pages/patientDashboard.html`.
* **👔 Interview Language (IVW):**
  * *"The `index.html` landing page acts as the client-side authentication gateway and role dispatcher. By integrating with `render.js` and `modals.js`, it implements zero-friction role selection, offloads authentication form rendering into asynchronous modals, and delegates state persistence to browser `localStorage`. Using HTML5 semantic markup and deferred script execution (`defer`), it minimizes critical rendering path blocking and achieves optimal Time to Interactive (TTI)."*

---

### 🔹 2. Dynamic Navigation Header Component (`header.js`)
* **🛋️ Layman Language:**
  * The digital nametag and compass at the top of every screen. If you are standing outside at the front entrance, it only displays the hospital's logo. Once you show your badge as an Admin, it hands you keys to "Add Doctor" and a "Logout" button. If a patient visits without logging in, it politely shows "Login" and "Sign Up". If a session badge expires, it immediately escorts the visitor back to the front entrance.
* **💻 Simple Tech Language:**
  * A modular JavaScript component that inspects `window.location.pathname`, `localStorage.getItem('userRole')`, and `localStorage.getItem('token')`. It dynamically creates and injects role-specific HTML into `<div id="header"></div>`. It also provides session termination functions (`logout()` and `logoutPatient()`), and attaches event listeners to dynamic login/signup modal triggers.
* **👔 Interview Language (IVW):**
  * *"The `header.js` component enforces Single Source of Truth (SSOT) navigation logic across both server-rendered Thymeleaf templates and client-side static pages. It encapsulates role-based conditional rendering, stateful authentication guardrails (redirecting invalid sessions), and clean session invalidation via `localStorage.removeItem()`."*

---

### 🔹 3. Universal Footer Component (`footer.js`)
* **🛋️ Layman Language:**
  * The hospital information board and directory plaque fixed at the bottom of every floor. No matter whether you are a patient, a doctor, or an admin, it always shows the hospital brand, copyright year, and three organized columns of helpful links: Company info, Customer Support, and Legal policies.
* **💻 Simple Tech Language:**
  * A reusable, static JavaScript UI component that targets `<div id="footer"></div>`. It injects a responsive HTML5 `<footer>` structure with a 3-column CSS flexbox layout (`.footer-container`, `.footer-logo`, and `.footer-links` divided into Company, Support, and Legals columns). It is self-executing (`renderFooter()`) upon script evaluation.
* **👔 Interview Language (IVW):**
  * *"The `footer.js` component exemplifies modular UI design principles by extracting repetitive footer HTML out of individual page templates into a single, maintainable client component. This guarantees brand consistency across all routes and reduces DOM maintenance overhead."*

---

### 🔹 4. Doctor Profile Card Component (`doctorCard.js`)
* **🛋️ Layman Language:**
  * A standardized digital ID card for every doctor. It displays the doctor's name, their medical specialty (like Cardiologist or Dentist), their work email, and clickable badges showing their shift hours. Depending on who is looking at the card, the action button changes: an Admin sees a red "Delete Doctor" button, while a Patient sees a "Book Now" appointment button.
* **💻 Simple Tech Language:**
  * An exported factory function `createDoctorCard(doctor)` that creates DOM elements (`div.doctor-card`, `div.doctor-info`, `div.card-actions`). It inspects `localStorage.getItem("userRole")` to conditionally attach an asynchronous admin delete handler (`deleteDoctor(doctor.id, token)`) or a patient booking handler.
* **👔 Interview Language (IVW):**
  * *"The `createDoctorCard` module is a polymorphic UI component. By decoupling doctor data representation from user role authorization at the component level, it enables code reuse between the Admin dashboard and Patient dashboard while dynamically adjusting interactive capabilities (mutation via DELETE vs. appointment scheduling) based on client authentication state."*

---

### 🔹 5. Patient Dashboard (`patientDashboard.html`)
* **🛋️ Layman Language:**
  * The public doctor browsing catalog and appointment hall for clinic patients. Patients can search any doctor by name, filter by medical specialty (e.g., Pediatrician, Orthopedic), or sort by available time shift (morning AM or afternoon PM), with an interactive booking modal.
* **💻 Simple Tech Language:**
  * A static HTML page with `#searchBar`, `#filterTime`, `#filterSpecialty`, `#content` (card grid), and `#modal`. It invokes `renderContent()` on body load and loads `patientDashboard.js` as an ES6 module to fetch doctors and apply real-time client-side filters.
* **👔 Interview Language (IVW):**
  * *"The `patientDashboard.html` architecture utilizes declarative HTML5 markup coupled with dynamic client-side hydration. By providing dedicated filter controls and mounting targets, it enables sub-millisecond client-side filtering over fetched doctor collections without necessitating full page reloads."*

---

## 📖 5. File-by-File Line Breakdown & Commentary

### 📄 1. `static/index.html`
* **Lines 1–12:** HTML5 doctype and English language declaration.
* **Lines 13–35:** `<head>` section: UTF-8 encoding, responsive viewport meta tag, favicon link, page title, stylesheets (`index.css`, `style.css`), and deferred script tags (`util.js`, `render.js`, `header.js`, `footer.js`, `modals.js`).
* **Lines 36–58:** Container and flexbox wrapper enclosing `#header` placeholder, `<main class="main-content">`, `<h2>Select Your Role</h2>`, and 3 role buttons (`#adminLogin`, `#doctorLogin`, `#patientLogin`).
* **Lines 59–75:** Dynamic `#footer` placeholder, universal modal structure (`#modal`, `.modal-content`, `#closeModal`, `#modal-body`), and `index.js` auth script.

---

### 📄 2. `static/js/components/header.js`
* **Lines 1–15 (`renderHeader` entry):** Finds `#header` DOM node; if missing, returns safely.
* **Lines 16–35 (Homepage handling):** If on root (`/` or `index.html`), removes stale `userRole` and `token` from `localStorage`, renders logo-only header, and exits.
* **Lines 36–52 (Session validation):** Retrieves `userRole` and `token`. If protected role lacks token, clears role, alerts session expiry, and redirects to `/`.
* **Lines 53–92 (Role navigation construction):**
  * Admin: Injects "Add Doctor" button (`openModal('addDoctor')`) and "Logout" link.
  * Doctor: Injects "Home" button and "Logout" link.
  * Patient: Injects "Login" and "Sign Up" modal buttons.
  * LoggedPatient: Injects "Home", "Appointments", and "Logout" buttons.
* **Lines 93–125 (Event listeners & helpers):** `attachHeaderButtonListeners()` binds click events to open login/signup modals. `logout()` clears storage and redirects to `/`. `logoutPatient()` resets role to `patient` and redirects to `/pages/patientDashboard.html`.

---

### 📄 3. `static/js/components/footer.js`
* **Lines 1–15 (`renderFooter`):** Finds `#footer` DOM node. Exits safely if absent.
* **Lines 16–45 (HTML Template):** Injects `.footer-container` with clinic logo, 2025 copyright text, and three semantic columns: Company (`About`, `Careers`, `Press`), Support (`Account`, `Help Center`, `Contact Us`), and Legals (`Terms & Conditions`, `Privacy Policy`, `Licensing`).
* **Lines 46–55:** Exposes `window.renderFooter` and immediately invokes `renderFooter()` upon load.

---

### 📄 4. `static/assets/css/index.css`
* **Lines 1–12:** Universal reset (`* { margin: 0; padding: 0; box-sizing: border-box; }`) and base typography (`Roboto`, 100% height).
* **Lines 13–20:** `.wrapper`: Vertical flexbox with `min-height: 100vh`.
* **Lines 21–28:** `h2`: 48px bold heading with `#003e3e` dark teal color and 50px bottom margin.
* **Lines 29–42:** `.main-content`: Flex center alignment, fixed background image (`index.png`), cover sizing.
* **Lines 43–62:** `button` and `.dashboard-btn`: 200px width, rounded corners (12px), teal `#015c5d` background with transition effects on hover (`#A62B1F` and `#003e3e`).

---

### 📄 5. `static/pages/patientDashboard.html`
* **Lines 1–20:** Doctype, `<head>` tags, favicon, links to `adminDashboard.css`, `style.css`, `patientDashboard.css`, and deferred component scripts.
* **Lines 21–35:** `<body onload="renderContent()">`, container, wrapper, and `#header`.
* **Lines 36–55:** Main controls: search input (`#searchBar`), filter toolbar with time dropdown (`#filterTime`: AM/PM) and specialty dropdown (`#filterSpecialty`: 14 medical specialties).
* **Lines 56–75:** Doctor cards mount container (`#content`), `#footer`, modal container (`#modal`), and deferred module script import for `patientDashboard.js`.

---
*Created as part of IBM Coursera Capstone Project — Module 4 Unit 1 Documentation.*

---

## 📋 Unit 1: Frontend Pages
### Chapter 5: Lab: Developing Services and Utilities

---

## 🎯 1. Chapter 5 Objectives & Architecture
Chapter 5 implements the asynchronous service client layer and wires up reactive, real-time dashboard controllers:
1. **API Service Modules:** Centralize backend HTTP interactions in `services/index.js`, `services/doctorServices.js`, `services/patientServices.js`, and `services/appointmentRecordService.js`.
2. **Role-Based Login Authentication:** Manage Admin and Doctor credential submission, capture returning JWT tokens, and persist to `localStorage`.
3. **Dynamic Filtering:** Debounced, client-side live filtering of doctor rosters and appointment records across multiple criteria (name, specialty, shift time, date).
4. **DOM Hydration & Factory Components:** Transform raw JSON arrays into interactive UI components (`doctorCard.js`, `patientRows.js`).

---

## 📁 2. Chapter 5 File Inventory

| Layer | File Path | Responsibilities |
| :--- | :--- | :--- |
| **Authentication Service** | `static/js/services/index.js` | Dispatches POST `/admin` and `/doctor/login`, stores JWT tokens, invokes `selectRole()` |
| **Doctor API Service** | `static/js/services/doctorServices.js` | Handles `getDoctors`, `deleteDoctor`, `saveDoctor`, and `filterDoctors` |
| **Patient API Service** | `static/js/services/patientServices.js` | Handles `patientSignup`, `patientLogin`, `getPatientData`, and `filterAppointments` |
| **Appointment Service** | `static/js/services/appointmentRecordService.js` | Handles `getAllAppointments`, `bookAppointment`, and `updateAppointment` |
| **Doctor UI Component** | `static/js/components/doctorCard.js` | Constructs doctor card with Admin delete or Patient booking actions |
| **Patient UI Component** | `static/js/components/patientRows.js` | Constructs appointment table rows with medical record and prescription links |
| **Admin Dashboard Brain** | `static/js/adminDashboard.js` | Manages doctor directory loading, search, specialty/time filtering, add-doctor modal |
| **Doctor Dashboard Brain** | `static/js/doctorDashboard.js` | Manages daily appointments table, calendar date picker, patient name search |
| **Patient Dashboard Brain** | `static/js/patientDashboard.js` | Manages patient doctor browsing, live filters, patient signup and login dialogs |

---

## 📖 3. Line Breakdown of Chapter 5 Modules

### 📄 `static/js/services/patientServices.js`
* **Lines 1–6:** Imports `API_BASE_URL` and defines `const PATIENT_API = API_BASE_URL + '/patient'`.
* **Lines 7–30 (`patientSignup`):** Dispatches asynchronous POST request with patient registration JSON payload. Returns `{ success: boolean, message: string }`.
* **Lines 31–43 (`patientLogin`):** Dispatches POST request to `/login` with credentials payload and returns fetch response.
* **Lines 44–56 (`getPatientData`):** Dispatches GET request to `${PATIENT_API}/${token}` to retrieve authenticated patient profile.
* **Lines 57–73 (`getPatientAppointments`):** Dispatches GET request to `${PATIENT_API}/${id}/${user}/${token}` to fetch scheduled appointments.
* **Lines 74–98 (`filterAppointments`):** Dispatches GET request to `${PATIENT_API}/filter/${condition}/${name}/${token}` to filter appointments.

---

### 📄 `static/js/patientDashboard.js`
* **Lines 1–10:** Module imports: `getDoctors`, `filterDoctors`, `openModal`, `createDoctorCard`, `patientSignup`, `patientLogin`.
* **Lines 11–29:** `DOMContentLoaded` hooks to load initial doctor cards and bind header modal triggers (`#patientSignup`, `#patientLogin`).
* **Lines 30–45 (`loadDoctorCards`):** Calls `getDoctors()`, clears `#content`, iterates and appends generated doctor cards.
* **Lines 46–84 (`filterDoctorsOnChange`):** Binds to `#searchBar`, `#filterTime`, `#filterSpecialty`. Dispatches multi-parameter query and renders matching cards or "No doctors found" notice.
* **Lines 85–106 (`signupPatient`):** Gathers form fields, invokes `patientSignup(data)`, displays alert, closes modal, and refreshes page.
* **Lines 107–137 (`loginPatient`):** Gathers credentials, invokes `patientLogin(data)`, stores JWT token, sets role to `loggedPatient`, and redirects to `loggedPatientDashboard.html`.

---

### 📄 `static/js/services/appointmentRecordService.js`
* **Lines 1–6:** Imports `API_BASE_URL` and defines `APPOINTMENT_API = `${API_BASE_URL}/appointments``.
* **Lines 7–18 (`getAllAppointments`):** Issues GET request to `${APPOINTMENT_API}/${date}/${patientName}/${token}`.
* **Lines 19–38 (`bookAppointment`):** Issues POST request to `${APPOINTMENT_API}/${token}` with appointment payload.
* **Lines 39–62 (`updateAppointment`):** Issues PUT request to `${APPOINTMENT_API}/${token}` with updated appointment payload.

---

### 📄 `static/js/components/patientRows.js`
* **Lines 1–11:** Creates table row (`<tr>`) displaying patient ID, name, phone, email, and prescription button icon.
* **Lines 12–21:** Attaches event listeners: clicking `.patient-id` routes to `patientRecord.html`; clicking `.prescription-btn` routes to `addPrescription.html`.
* **Lines 22–24:** Returns constructed `<tr>` element.

---

## 📋 Unit 2: Spring MVC & Thymeleaf Login Gatekeeper
### Chapters 1 & 4: Lab: Creating an MVC for Login

### 🎯 Summary
Configures Spring Boot Thymeleaf template loading and static file serving in `application.properties`, and implements `DashboardController.java` as a gatekeeper for `/adminDashboard/{token}` and `/doctorDashboard/{token}`.

### 📁 Implemented / Verified Files
1. **`application.properties`**:
   * `spring.web.resources.static-locations=classpath:/static/`
   * `spring.thymeleaf.prefix=classpath:/templates/`
   * `spring.thymeleaf.suffix=.html`
   * `spring.thymeleaf.mode=HTML`
   * `spring.thymeleaf.cache=false`
   * `spring.thymeleaf.encoding=UTF-8`
2. **`DashboardController.java`** (`mvc/DashboardController.java`):
   * Annotated with `@Controller` (returns HTML view names instead of JSON).
   * Routes `@GetMapping("/adminDashboard/{token}")` and `@GetMapping("/doctorDashboard/{token}")`.
   * Calls `service.validateToken(token, role)`: if returned map is empty, returns `"admin/adminDashboard"` or `"doctor/doctorDashboard"`; otherwise redirects to `"/"`.
3. **`Service.java`** (`validateToken`):
   * Updated to return `200 OK` with an empty `Map` when token validation passes, matching `DashboardController`'s `isEmpty()` check.
