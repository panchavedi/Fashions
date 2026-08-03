package com.Ecommerce.Trends.auth.dto;

import com.Ecommerce.Trends.entities.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * DTO encapsulating the user's profile information
 * including personal details, addresses, and assigned roles.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailsDto {

    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private List<Address> addressList;
    private Object authorityList;
}
