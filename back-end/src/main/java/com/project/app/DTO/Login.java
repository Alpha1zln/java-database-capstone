// This tells Java which folder package this login DTO file belongs to inside our backend project
package com.project.back_end.DTO;

// This imports @JsonAlias so Jackson also accepts "email" or "username" JSON keys from the frontend UI
import com.fasterxml.jackson.annotation.JsonAlias;

// This defines our Login DTO class, a simple container that catches login credentials sent from the frontend
public class Login {

    // Also accept "email" or "username" in incoming JSON so both UI forms and Postman work cleanly
    @JsonAlias({"email", "username"})

    // Stores the user's unique login ID (this will be an email for Doctor/Patient, or a username for Admin)
    private String identifier;

    // Stores the secret password typed by the user when trying to sign in
    private String password;

    // Getter method that lets our login service read the user's identifier (email or username)
    public String getIdentifier() {

        // Return the stored identifier string
        return identifier;

    // Close getIdentifier
    }

    // Setter method that lets Spring Boot automatically fill in the identifier from incoming JSON login data
    public void setIdentifier(String identifier) {

        // Save the incoming identifier into this object
        this.identifier = identifier;

    // Close setIdentifier
    }

    // Getter method that lets our login service read the password typed by the user
    public String getPassword() {

        // Return the stored password string
        return password;

    // Close getPassword
    }

    // Setter method that lets Spring Boot automatically fill in the password from incoming JSON login data
    public void setPassword(String password) {

        // Save the incoming password into this object
        this.password = password;

    // Close setPassword
    }

// Close the Login class
}
