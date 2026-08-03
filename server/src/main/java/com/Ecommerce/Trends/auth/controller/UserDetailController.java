package com.Ecommerce.Trends.auth.controller;

import com.Ecommerce.Trends.auth.dto.UserDetailsDto;
import com.Ecommerce.Trends.auth.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * Controller that provides user profile information
 * for the currently authenticated user.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/user")
public class UserDetailController {

    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Fetches the profile details of the logged-in user.
     */
    @GetMapping("/profile")
    public ResponseEntity<UserDetailsDto> getUserProfile(Principal principal) {
        User currentUser = (User) userDetailsService.loadUserByUsername(principal.getName());

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserDetailsDto profileDto = UserDetailsDto.builder()
                .id(currentUser.getId())
                .firstName(currentUser.getFirstName())
                .lastName(currentUser.getLastName())
                .email(currentUser.getEmail())
                .phoneNumber(currentUser.getPhoneNumber())
                .addressList(currentUser.getAddressList())
                .authorityList(currentUser.getAuthorities().toArray())
                .build();

        return ResponseEntity.ok(profileDto);
    }
}
