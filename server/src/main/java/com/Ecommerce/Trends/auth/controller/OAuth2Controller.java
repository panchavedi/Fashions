package com.Ecommerce.Trends.auth.controller;

import com.Ecommerce.Trends.auth.config.JWTTokenHelper;
import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.auth.services.OAuth2Service;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * Handles OAuth2 callback after successful Google authentication.
 * Generates a JWT token and redirects the user to the frontend.
 */
@RestController
@CrossOrigin
@RequestMapping("/oauth2")
public class OAuth2Controller {

    @Autowired
    private OAuth2Service oAuth2Service;

    @Autowired
    private JWTTokenHelper jwtTokenHelper;

    @GetMapping("/success")
    public void callbackOAuth2(@AuthenticationPrincipal OAuth2User oAuth2User, HttpServletResponse response) throws IOException {

        String emailAddress = oAuth2User.getAttribute("email");
        User existingUser = oAuth2Service.getUser(emailAddress);

        if (existingUser == null) {
            existingUser = oAuth2Service.createUser(oAuth2User, "google");
        }

        String accessToken = jwtTokenHelper.generateToken(existingUser.getUsername());
        String redirectUrl = "http://localhost:3000/oauth2/callback?token=" + accessToken;
        response.sendRedirect(redirectUrl);
    }
}
