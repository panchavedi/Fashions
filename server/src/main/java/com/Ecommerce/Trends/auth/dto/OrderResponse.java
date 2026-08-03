package com.Ecommerce.Trends.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * DTO representing the response after placing an order,
 * containing order ID and payment credentials if applicable.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private UUID orderId;
    private String paymentMethod;
    private Map<String, String> credentials;
}
