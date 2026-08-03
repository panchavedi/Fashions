package com.Ecommerce.Trends.controllers;

import com.Ecommerce.Trends.auth.dto.OrderResponse;
import com.Ecommerce.Trends.dto.OrderDetails;
import com.Ecommerce.Trends.dto.OrderRequest;
import com.Ecommerce.Trends.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for managing customer orders.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Places a new order for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest, Principal principal) throws Exception {
        OrderResponse result = orderService.createOrder(orderRequest, principal);
        return ResponseEntity.ok(result);
    }

    /**
     * Updates the payment status for an existing order.
     */
    @PostMapping("/update-payment")
    public ResponseEntity<?> updatePaymentStatus(@RequestBody Map<String, String> request) {
        String paymentIntentId = request.get("paymentIntent");
        String paymentStatus = request.get("status");
        Map<String, String> result = orderService.updateStatus(paymentIntentId, paymentStatus);
        return ResponseEntity.ok(result);
    }

    /**
     * Cancels an existing order if it belongs to the authenticated user.
     */
    @PostMapping("/cancel/{id}")
    public ResponseEntity<?> cancelOrder(@PathVariable UUID id, Principal principal) {
        orderService.cancelOrder(id, principal);
        return ResponseEntity.ok().build();
    }

    /**
     * Retrieves all orders placed by the currently logged-in user.
     */
    @GetMapping("/user")
    public ResponseEntity<List<OrderDetails>> getOrderByUser(Principal principal) {
        List<OrderDetails> userOrders = orderService.getOrdersByUser(principal.getName());
        return ResponseEntity.ok(userOrders);
    }
}
