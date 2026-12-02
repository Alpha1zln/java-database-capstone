// This tells Java which folder package this web page controller belongs to
package com.project.back_end.mvc;

// This imports our shared coordinator Service class to check if a user's JWT badge is valid
import com.project.back_end.services.Service;

// This imports ResponseEntity so we can check the validation reply returned by Service
import org.springframework.http.ResponseEntity;

// This imports @Controller to tell Spring Boot: "This class returns HTML webpage views, NOT raw JSON"
import org.springframework.stereotype.Controller;

// This imports @GetMapping so this controller listens for browser page visits (HTTP GET requests)
import org.springframework.web.bind.annotation.GetMapping;

// This imports @PathVariable to grab the JWT token directly out of the browser web address (URL)
import org.springframework.web.bind.annotation.PathVariable;

// This imports Map so we can read the key-value validation reply returned by Service
import java.util.Map;

// Marks this class as a Spring MVC Controller that serves Thymeleaf HTML templates
@Controller

// Gatekeeper controller that checks security tokens before letting Admins or Doctors open their HTML dashboards
public class DashboardController {

    // Stores a reference to our shared Service class used for token verification
    private final Service service;

    // Constructor injection: Spring automatically hands over our shared Service object at startup
    public DashboardController(Service service) {

        // Save the injected Service into our field
        this.service = service;

    // Close the constructor
    }

    // Listens for browser visits to /adminDashboard/{token} after an Admin logs in
    @GetMapping("/adminDashboard/{token}")

    // Checks the Admin's token and either opens the Admin HTML page or sends them back home
    public String adminDashboard(@PathVariable String token) {

        // Ask Service to verify whether this token is genuine and belongs to an Admin
        ResponseEntity<Map<String, String>> validationResponse = service.validateToken(token, "admin");

        // Grab the response map returned inside the validation result
        Map<String, String> responseBody = validationResponse.getBody();

        // If the map is empty, the token passed all checks and is completely valid
        if (responseBody != null && responseBody.isEmpty()) {

            // Tell Thymeleaf to load and show templates/admin/adminDashboard.html
            return "admin/adminDashboard";

        // Close valid token check
        }

        // Token was invalid, expired, or fake: send the visitor back to the main login landing page
        return "redirect:/";

    // Close adminDashboard method
    }

    // Listens for browser visits to /doctorDashboard/{token} after a Doctor logs in
    @GetMapping("/doctorDashboard/{token}")

    // Checks the Doctor's token and either opens the Doctor HTML page or sends them back home
    public String doctorDashboard(@PathVariable String token) {

        // Ask Service to verify whether this token is genuine and belongs to a Doctor
        ResponseEntity<Map<String, String>> validationResponse = service.validateToken(token, "doctor");

        // Grab the response map returned inside the validation result
        Map<String, String> responseBody = validationResponse.getBody();

        // If the map is empty, the token passed all checks and is completely valid
        if (responseBody != null && responseBody.isEmpty()) {

            // Tell Thymeleaf to load and show templates/doctor/doctorDashboard.html
            return "doctor/doctorDashboard";

        // Close valid token check
        }

        // Token was invalid, expired, or fake: send the visitor back to the main login landing page
        return "redirect:/";

    // Close doctorDashboard method
    }

// Close DashboardController class
}
