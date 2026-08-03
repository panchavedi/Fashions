package com.Ecommerce.Trends.services;

import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.dto.AddressRequest;
import com.Ecommerce.Trends.entities.Address;
import com.Ecommerce.Trends.repositories.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.UUID;

/**
 * Service to manage customer shipping addresses.
 */
@Service
public class AddressService {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AddressRepository addressRepository;

    /**
     * Builds and saves a new address linked to the authenticated user.
     */
    public Address createAddress(AddressRequest request, Principal principal) {
        User currentUser = (User) userDetailsService.loadUserByUsername(principal.getName());

        Address newAddress = Address.builder()
                .name(request.getName())
                .street(request.getStreet())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .phoneNumber(request.getPhoneNumber())
                .user(currentUser)
                .build();

        return addressRepository.save(newAddress);
    }

    /**
     * Removes an address by its ID.
     */
    public void deleteAddress(UUID addressId) {
        addressRepository.deleteById(addressId);
    }
}
