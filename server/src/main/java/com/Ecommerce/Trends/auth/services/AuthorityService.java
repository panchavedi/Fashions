package com.Ecommerce.Trends.auth.services;

import com.Ecommerce.Trends.auth.entities.Authority;
import com.Ecommerce.Trends.auth.repositories.AuthorityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing user authorities (roles).
 */
@Service
public class AuthorityService {

    @Autowired
    private AuthorityRepository authorityRepository;

    /**
     * Retrieves the default USER role authority.
     */
    public List<Authority> getUserAuthority() {
        Authority userRole = authorityRepository.findByRoleCode("USER");
        List<Authority> roleList = new ArrayList<>();
        roleList.add(userRole);
        return roleList;
    }

    /**
     * Persists a new authority with the specified role code and description.
     */
    public Authority createAuthority(String role, String description) {
        Authority newAuthority = Authority.builder()
                .roleCode(role)
                .roleDescription(description)
                .build();
        return authorityRepository.save(newAuthority);
    }
}
