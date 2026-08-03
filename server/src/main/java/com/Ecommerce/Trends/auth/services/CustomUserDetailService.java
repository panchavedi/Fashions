package com.Ecommerce.Trends.auth.services;

import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.auth.repositories.UserDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom implementation of Spring Security's UserDetailsService
 * that loads user data from the database by email address.
 */
@Service
public class CustomUserDetailService implements UserDetailsService {

    @Autowired
    private UserDetailRepository userDetailRepository;

    @Override
    public UserDetails loadUserByUsername(String emailAddress) throws UsernameNotFoundException {
        User foundUser = userDetailRepository.findByEmail(emailAddress);

        if (foundUser == null) {
            throw new UsernameNotFoundException("No account found with email: " + emailAddress);
        }

        return foundUser;
    }
}
