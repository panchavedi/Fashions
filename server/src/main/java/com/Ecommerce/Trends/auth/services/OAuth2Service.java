package com.Ecommerce.Trends.auth.services;

import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.auth.repositories.UserDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/**
 * Service for managing users authenticated through OAuth2 providers (e.g., Google).
 */
@Service
public class OAuth2Service {

    @Autowired
    private UserDetailRepository userDetailRepository;

    @Autowired
    private AuthorityService authorityService;

    /**
     * Looks up an existing user by their email address.
     */
    public User getUser(String emailAddress) {
        return userDetailRepository.findByEmail(emailAddress);
    }

    /**
     * Creates a new user account from OAuth2 profile attributes.
     */
    public User createUser(OAuth2User oAuth2User, String provider) {
        String givenName = oAuth2User.getAttribute("given_name");
        String familyName = oAuth2User.getAttribute("family_name");
        String emailAddress = oAuth2User.getAttribute("email");

        User newUser = User.builder()
                .firstName(givenName)
                .lastName(familyName)
                .email(emailAddress)
                .provider(provider)
                .enabled(true)
                .authorities(authorityService.getUserAuthority())
                .build();

        return userDetailRepository.save(newUser);
    }
}
