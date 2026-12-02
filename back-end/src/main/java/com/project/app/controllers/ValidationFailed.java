// This tells Java which folder package this global validation error handler belongs to
package com.project.back_end.controllers;

// This imports HttpStatus so we can respond with HTTP 400 Bad Request whenever user input is invalid
import org.springframework.http.HttpStatus;

// This imports ResponseEntity so our handler returns both a 400 status code and a clean JSON message
import org.springframework.http.ResponseEntity;

// This imports MethodArgumentNotValidException, the error Spring throws when @Valid checks fail
import org.springframework.web.bind.MethodArgumentNotValidException;

// This imports @ExceptionHandler to tell Spring which specific error method should run when validation breaks
import org.springframework.web.bind.annotation.ExceptionHandler;

// This imports @RestControllerAdvice to make this a global safety net listening across ALL REST controllers
import org.springframework.web.bind.annotation.RestControllerAdvice;

// This imports FieldError, which holds details about which input field failed (like email or phone) and why
import org.springframework.validation.FieldError;

// This imports HashMap to build a clean JSON key-value error dictionary
import java.util.HashMap;

// This imports Map for the return type of our error response
import java.util.Map;

// Combines @ControllerAdvice + @ResponseBody so any validation failure across any controller returns JSON cleanly
@RestControllerAdvice

// Global exception handler class that catches invalid request body data and formats friendly error responses
public class ValidationFailed {

    // Tells Spring: "Run this method automatically whenever @Valid catches bad input in a controller"
    @ExceptionHandler(MethodArgumentNotValidException.class)

    // Extracts validation error messages from the exception and sends back a 400 Bad Request JSON reply
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {

        // Create an empty map to store our JSON error response message
        Map<String, String> errors = new HashMap<>();

        // Loop through every field error collected by Spring's validation checker
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {

            // Read the friendly human-readable validation message defined on that model field
            String errorMessage = error.getDefaultMessage();

            // Put that error message into the JSON response under the key "message"
            errors.put("message", "" + errorMessage);

        // Close loop over field errors
        }

        // Send back HTTP 400 Bad Request along with the error message map
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);

    // Close handleValidationException method
    }

// Close ValidationFailed class
}