package com.Ecommerce.Trends.auth.services;

import com.Ecommerce.Trends.auth.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Service responsible for sending verification emails to newly registered users.
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String senderAddress;

    private static final String APP_NAME = "DashingTrends";

    /**
     * Composes and sends a verification email to the given user.
     */
    public String sendMail(User user) {
        String emailSubject = "Email Verification - " + APP_NAME;

        StringBuilder bodyBuilder = new StringBuilder();
        bodyBuilder.append("Hi ").append(user.getUsername()).append(",\n");
        bodyBuilder.append("Your verification code is: ").append(user.getVerificationCode()).append("\n");
        bodyBuilder.append("Please use this code to verify your email address.\n");
        bodyBuilder.append("Regards,\n");
        bodyBuilder.append(APP_NAME);

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(senderAddress);
            mailMessage.setTo(user.getEmail());
            mailMessage.setSubject(emailSubject);
            mailMessage.setText(bodyBuilder.toString());

            javaMailSender.send(mailMessage);
        } catch (Exception ex) {
            return "Failed to send verification email";
        }
        return "Verification email sent successfully";
    }
}
