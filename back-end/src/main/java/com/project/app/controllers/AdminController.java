// This tells Java which folder package this admin web controller belongs to
package com.project.back_end.controllers;

// This imports our Admin database entity model used to receive username and password
import com.project.back_end.models.Admin;

// This imports our shared coordinator Service class to check admin login credentials
import com.project.back_end.services.Service;

// This imports ResponseEntity so we can send back HTTP status codes along with JSON tokens
import org.springframework.http.ResponseEntity;

// This imports @PostMapping to listen for HTTP POST requests (used for sending login passwords securely)
import org.springframework.web.bind.annotation.PostMapping;

// This imports @RequestBody so Spring converts incoming JSON login data into an Admin Java object
import org.springframework.web.bind.annotation.RequestBody;

// This imports @RequestMapping to set the base web address prefix for all routes in this controller
import org.springframework.web.bind.annotation.RequestMapping;

// This imports @RestController so Spring treats this class as a JSON REST API controller
import org.springframework.web.bind.annotation.RestController;

// This imports Map so our response can return key-value JSON pairs like {"token": "..."}
import java.util.Map;

// Marks this class as a REST API controller that handles web requests and returns JSON
@RestController

// Sets the base URL route for this controller using api.path from application.properties + "admin"
@RequestMapping("${api.path}" + "admin")

// Handles administrator web authentication requests
public class AdminController {

    // Stores a reference to our shared Service class containing admin validation logic
    private final Service service;

    // Constructor injection: Spring automatically hands over our Service object at startup
    public AdminController(Service service) {

        // Save the injected Service into our field
        this.service = service;

    // Close the constructor
    }

    // Handles HTTP POST requests to /admin when an administrator submits login credentials
    @PostMapping

    // Reads the Admin username and password JSON body and asks Service to verify and issue a JWT token
    public ResponseEntity<Map<String, String>> adminLogin(@RequestBody Admin admin) {

        // Delegate login verification and token creation to Service and return its HTTP response
        return service.validateAdmin(admin);

    // Close adminLogin method
    }

// Close AdminController class
}
