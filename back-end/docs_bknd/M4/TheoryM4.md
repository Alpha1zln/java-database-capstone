# Theory — Module 4: Frontend Architecture & Role-Based Dashboards

## Unit 1: Frontend Pages & Common Services

### 1. What is Thymeleaf and Why is it Used with Spring Boot?
* **Definition:** Thymeleaf is a modern server-side Java template engine for web environments.
* **Why it's used:**
  * **Natural Templating:** Unlike JSP, Thymeleaf files are standard HTML files (`.html`). They can be opened directly in a browser as static mockups without running a web server.
  * **Server-Side Variable Interpolation:** Uses HTML attributes like `th:text`, `th:href`, and `th:src` to inject server data, paths, and internationalized messages before serving the page.
  * **Spring Boot Integration:** Seamlessly integrates with Spring MVC controllers via `@Controller` and `Model` or `ModelAndView`.

---

### 2. How Does JWT-Based Authentication Work in Single Page / Thymeleaf Dashboards?
* **Flow:**
  1. The user selects their role (e.g., Admin or Doctor) and submits credentials (email/username + password) on `index.html`.
  2. The frontend sends a `POST` request to the backend auth endpoint (`/admin/login` or `/doctor/login`).
  3. On success, the backend generates and returns a signed JSON Web Token (JWT).
  4. The frontend saves this token in the browser's `localStorage` (`localStorage.setItem('token', jwtToken)`).
  5. On subsequent protected API requests (e.g., adding a doctor, fetching private appointments), JavaScript includes the token in the HTTP request header:
     ```http
     Authorization: Bearer <jwt_token>
     ```
  6. On logout, the token is cleared from `localStorage` (`localStorage.clear()`), and the user is redirected to the login screen.

---

### 3. What is the Purpose of `type="module"` in JavaScript `<script>` Tags?
* **Modular Codebase:** Allows splitting frontend JavaScript into separate specialized files using ES6 `import` and `export` statements.
* **Strict Mode by Default:** All ES modules execute in JavaScript strict mode (`"use strict"`), preventing accidental global variable pollution.
* **Deferred Execution:** Module scripts automatically behave as if they have `defer` enabled; they do not block HTML parsing and execute after the DOM document is constructed.

---

### 4. Comparison: `localStorage` vs `sessionStorage` vs `Cookies`

| Feature | `localStorage` (What we use) | `sessionStorage` | `Cookies` |
| :--- | :--- | :--- | :--- |
| **Lifetime** | Persists indefinitely until explicitly cleared by code or user. | Persists only for the duration of the browser tab session. | Set by server with expiration date (`Max-Age`). |
| **Capacity** | ~5MB to 10MB per origin. | ~5MB per origin. | ~4KB per cookie. |
| **Server Transfer** | Never sent automatically with HTTP requests. Kept strictly on client side. | Never sent with HTTP requests. | Automatically sent with every single HTTP request to the matching domain. |
| **Best Used For** | Storing client application state, user preferences, and JWT tokens for SPA/dashboards. | Temporary wizard steps or single-session form data. | Server-side session IDs (`JSESSIONID`) and HTTP-only authentication tokens. |

---
*Created as part of IBM Coursera Capstone Project — Module 4 Unit 1 Theory Notes.*
