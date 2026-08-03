package com.Ecommerce.Trends.auth.services;

import com.Ecommerce.Trends.auth.dto.RegistrationRequest;
import com.Ecommerce.Trends.auth.dto.RegistrationResponse;
import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.auth.helper.VerificationCodeGenerator;
import com.Ecommerce.Trends.auth.repositories.UserDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerErrorException;

/**
 * Service that handles new user registration, including
 * duplicate email checks and sending verification emails.
 */
@Service
public class RegistrationService {

    @Autowired
    private UserDetailRepository userDetailRepository;

    @Autowired
    private AuthorityService authorityService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    /**
     * Registers a new user after validating that the email is not already taken.
     */
    public RegistrationResponse createUser(RegistrationRequest request) {

        User existingUser = userDetailRepository.findByEmail(request.getEmail());

        if (existingUser != null) {
            return RegistrationResponse.builder()
                    .code(400)
                    .message("An account with this email already exists!")
                    .build();
        }

        try {
            String verificationCode = VerificationCodeGenerator.generateCode();
            String encodedPassword = passwordEncoder.encode(request.getPassword());

            User newUser = new User();
            newUser.setFirstName(request.getFirstName());
            newUser.setLastName(request.getLastName());
            newUser.setEmail(request.getEmail());
            newUser.setPassword(encodedPassword);
            newUser.setProvider("manual");
            newUser.setEnabled(false);
            newUser.setVerificationCode(verificationCode);
            newUser.setAuthorities(authorityService.getUserAuthority());

            userDetailRepository.save(newUser);
            emailService.sendMail(newUser);

            return RegistrationResponse.builder()
                    .code(200)
                    .message("Account created successfully!")
                    .build();

        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            throw new ServerErrorException(ex.getMessage(), ex.getCause());
        }
    }

    /**
     * Marks a user as verified/enabled after successful code validation.
     */
    public void verifyUser(String emailAddress) {
        User userToVerify = userDetailRepository.findByEmail(emailAddress);
        userToVerify.setEnabled(true);
        userDetailRepository.save(userToVerify);
    }
}
