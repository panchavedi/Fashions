package com.Ecommerce.Trends.controllers;

import com.Ecommerce.Trends.dto.AddressRequest;
import com.Ecommerce.Trends.entities.Address;
import com.Ecommerce.Trends.services.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

/**
 * REST controller for managing user shipping addresses.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * Creates a new shipping address for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<Address> createAddress(@RequestBody AddressRequest addressRequest, Principal principal) {
        Address savedAddress = addressService.createAddress(addressRequest, principal);
        return ResponseEntity.ok(savedAddress);
    }

    /**
     * Removes an address by its unique identifier.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAddress(@PathVariable UUID id) {
        addressService.deleteAddress(id);
        return ResponseEntity.ok().build();
    }
}
