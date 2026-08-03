package com.Ecommerce.Trends.auth.controller;

import com.Ecommerce.Trends.auth.config.JWTTokenHelper;
import com.Ecommerce.Trends.auth.dto.LoginRequest;
import com.Ecommerce.Trends.auth.dto.RegistrationRequest;
import com.Ecommerce.Trends.auth.dto.RegistrationResponse;
import com.Ecommerce.Trends.auth.dto.UserToken;
import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.auth.services.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for handling user authentication and registration flows.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JWTTokenHelper jwtTokenHelper;

    /**
     * Authenticates user credentials and returns a JWT token on success.
     */
    @PostMapping("/login")
    public ResponseEntity<UserToken> login(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication unauthenticatedToken = UsernamePasswordAuthenticationToken
                    .unauthenticated(loginRequest.getUserName(), loginRequest.getPassword());

            Authentication authResult = this.authenticationManager.authenticate(unauthenticatedToken);

            if (authResult.isAuthenticated()) {
                User authenticatedUser = (User) authResult.getPrincipal();

                if (!authenticatedUser.isEnabled()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }

                String generatedToken = jwtTokenHelper.generateToken(authenticatedUser.getEmail());
                UserToken tokenResponse = UserToken.builder().token(generatedToken).build();
                return ResponseEntity.ok(tokenResponse);
            }

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    /**
     * Registers a new user account and triggers verification email.
     */
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@RequestBody RegistrationRequest request) {
        RegistrationResponse result = registrationService.createUser(request);

        HttpStatus responseStatus = result.getCode() == 200 ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(result, responseStatus);
    }

    /**
     * Verifies the user's email using the provided verification code.
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> requestBody) {
        String emailAddress = requestBody.get("userName");
        String verificationCode = requestBody.get("code");

        User foundUser = (User) userDetailsService.loadUserByUsername(emailAddress);
        if (foundUser != null && foundUser.getVerificationCode().equals(verificationCode)) {
            registrationService.verifyUser(emailAddress);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }
}
