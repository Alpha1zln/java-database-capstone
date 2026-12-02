// This tells Java which folder package this security token service belongs to
package com.project.back_end.services;

// This imports our Admin entity model so we can look up admin records when checking tokens
import com.project.back_end.models.Admin;

// This imports our Doctor entity model so we can look up doctor records when checking tokens
import com.project.back_end.models.Doctor;

// This imports our Patient entity model so we can look up patient records when checking tokens
import com.project.back_end.models.Patient;

// This imports AdminRepository so we can search the database for an admin's username
import com.project.back_end.repo.AdminRepository;

// This imports DoctorRepository so we can search the database for a doctor's email
import com.project.back_end.repo.DoctorRepository;

// This imports PatientRepository so we can search the database for a patient's email
import com.project.back_end.repo.PatientRepository;

// This imports Jwts, the main JWT library builder used to create and verify security tokens
import io.jsonwebtoken.Jwts;

// This imports Keys, a helper tool that converts our secret password text into a cryptographic key
import io.jsonwebtoken.security.Keys;

// This imports @Value so Spring Boot can read our jwt.secret value from application.properties
import org.springframework.beans.factory.annotation.Value;

// This imports @Component so Spring creates and manages one shared copy of TokenService automatically
import org.springframework.stereotype.Component;

// This imports SecretKey, the Java cryptographic key object used to sign and lock our JWT badges
import javax.crypto.SecretKey;

// This imports StandardCharsets so we convert our secret password text into bytes cleanly using UTF-8
import java.nio.charset.StandardCharsets;

// This imports Date so we can stamp each token with a creation time and a 7-day expiration time
import java.util.Date;

// Marks this class as a Spring-managed component so other services can easily borrow it
@Component

// This service creates, reads, and verifies encrypted JWT login badges (tokens) for all clinic users
public class TokenService {

    // Stores a reference to the Admin database clerk
    private final AdminRepository adminRepository;

    // Stores a reference to the Doctor database clerk
    private final DoctorRepository doctorRepository;

    // Stores a reference to the Patient database clerk
    private final PatientRepository patientRepository;

    // Holds our secret signing password injected safely from application.properties
    @Value("${jwt.secret}")
    private String jwtSecret;

    // Constructor injection: Spring automatically hands all three repositories when building TokenService
    public TokenService(AdminRepository adminRepository,
                        DoctorRepository doctorRepository,
                        PatientRepository patientRepository) {

        // Save the injected Admin repository into our field
        this.adminRepository = adminRepository;

        // Save the injected Doctor repository into our field
        this.doctorRepository = doctorRepository;

        // Save the injected Patient repository into our field
        this.patientRepository = patientRepository;

    // Close the constructor
    }

    // Helper method that turns our secret password string into a cryptographic HMAC-SHA signing key
    private SecretKey getSigningKey() {

        // Convert our secret string into UTF-8 bytes and build a secure HMAC signing key
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

    // Close getSigningKey
    }

    // Creates a signed 7-day JWT passkey badge containing the user's unique email or username
    public String generateToken(String identifier) {

        // Capture the exact current date and time when the user logged in
        Date now = new Date();

        // Calculate the expiration date exactly 7 days (in milliseconds) from right now
        Date expiryDate = new Date(now.getTime() + 1000L * 60 * 60 * 24 * 7);

        // Build, digitally sign, and pack the JWT badge into a compact text string
        return Jwts.builder()

                // Store the user's email or username as the main identity ("subject") inside the badge
                .subject(identifier)

                // Stamp the creation time on the badge
                .issuedAt(now)

                // Stamp the 7-day expiration deadline on the badge
                .expiration(expiryDate)

                // Lock the badge with our secret hospital key so nobody can fake or alter it
                .signWith(getSigningKey())

                // Turn the finished token into a clean text string
                .compact();

    // Close generateToken
    }

    // Opens a JWT token, verifies its signature is genuine, and reads back the user's identifier (email or username)
    public String extractIdentifier(String token) {

        // Verify the token using our secret key, unpack its hidden data, and return the subject identity
        return Jwts.parser()

                // Give the parser our secret key so it can check for tampering or expiration
                .verifyWith(getSigningKey())

                // Construct the token reader
                .build()

                // Verify and unpack the signed token data
                .parseSignedClaims(token)

                // Open the data payload inside the token
                .getPayload()

                // Read and return the saved user identifier (email or username)
                .getSubject();

    // Close extractIdentifier
    }

    // Convenience helper alias that forwards to extractIdentifier for callers expecting extractEmail
    public String extractEmail(String token) {

        // Delegate directly to extractIdentifier so token parsing logic lives in one single place
        return extractIdentifier(token);

    // Close extractEmail
    }

    // Checks whether a given token is authentic, unexpired, and actually belongs to a real user of that role
    public boolean validateToken(String token, String user) {

        // Wrap in try-catch so expired, fake, or broken tokens return false instead of crashing
        try {

            // Extract the email or username hidden inside the token
            String identifier = extractIdentifier(token);

            // If no identifier could be extracted, reject the token immediately
            if (identifier == null || identifier.isBlank()) {

                // Return false meaning invalid token
                return false;

            // Close blank check
            }

            // If the requester claims to be an Admin, check the Admin table by username
            if ("admin".equalsIgnoreCase(user)) {

                // Look up the Admin account in MySQL
                Admin admin = adminRepository.findByUsername(identifier);

                // Return true only if a matching Admin actually exists
                return admin != null;

            // If the requester claims to be a Doctor, check the Doctor table by email
            } else if ("doctor".equalsIgnoreCase(user)) {

                // Look up the Doctor account in MySQL
                Doctor doctor = doctorRepository.findByEmail(identifier);

                // Return true only if a matching Doctor actually exists
                return doctor != null;

            // If the requester claims to be a Patient, check the Patient table by email
            } else if ("patient".equalsIgnoreCase(user)) {

                // Look up the Patient account in MySQL
                Patient patient = patientRepository.findByEmail(identifier);

                // Return true only if a matching Patient actually exists
                return patient != null;

            // Close role selection checks
            }

            // If an unknown role name was passed in, reject the token
            return false;

        // Catch any JWT parsing, signature, or expiration errors
        } catch (Exception e) {

            // Safely return false whenever anything is wrong with the token
            return false;

        // Close try-catch block
        }

    // Close validateToken
    }

// Close the TokenService class
}
