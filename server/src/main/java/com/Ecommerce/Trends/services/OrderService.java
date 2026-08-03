package com.Ecommerce.Trends.services;

import com.stripe.model.PaymentIntent;
import com.Ecommerce.Trends.auth.dto.OrderResponse;
import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.dto.OrderDetails;
import com.Ecommerce.Trends.dto.OrderItemDetail;
import com.Ecommerce.Trends.dto.OrderRequest;
import com.Ecommerce.Trends.entities.*;
import com.Ecommerce.Trends.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.*;

/**
 * Service orchestrating order creation, payment updates, and order history retrieval.
 */
@Service
public class OrderService {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentIntentService paymentIntentService;

    /**
     * Constructs and saves a new order, returning the order ID and payment credentials.
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request, Principal principal) throws Exception {
        User orderingUser = (User) userDetailsService.loadUserByUsername(principal.getName());

        Address shippingAddress = orderingUser.getAddressList().stream()
                .filter(addr -> request.getAddressId().equals(addr.getId()))
                .findFirst()
                .orElseThrow(BadRequestException::new);

        Order newOrder = Order.builder()
                .user(orderingUser)
                .address(shippingAddress)
                .totalAmount(request.getTotalAmount())
                .orderDate(request.getOrderDate())
                .discount(request.getDiscount())
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .paymentMethod(request.getPaymentMethod())
                .orderStatus(OrderStatus.PENDING)
                .build();

        List<OrderItem> items = request.getOrderItemRequests().stream().map(itemRequest -> {
            try {
                Product orderedProduct = productService.fetchProductById(itemRequest.getProductId());
                return OrderItem.builder()
                        .product(orderedProduct)
                        .productVariantId(itemRequest.getProductVariantId())
                        .quantity(itemRequest.getQuantity())
                        .order(newOrder)
                        .build();
            } catch (Exception ex) {
                throw new RuntimeException("Failed to fetch product", ex);
            }
        }).toList();

        newOrder.setOrderItemList(items);

        Payment paymentDetails = Payment.builder()
                .paymentStatus(PaymentStatus.PENDING)
                .paymentDate(new Date())
                .order(newOrder)
                .amount(newOrder.getTotalAmount())
                .paymentMethod(newOrder.getPaymentMethod())
                .build();

        newOrder.setPayment(paymentDetails);

        Order persistedOrder = orderRepository.save(newOrder);

        OrderResponse responseDto = OrderResponse.builder()
                .paymentMethod(request.getPaymentMethod())
                .orderId(persistedOrder.getId())
                .build();

        if ("CARD".equalsIgnoreCase(request.getPaymentMethod())) {
            responseDto.setCredentials(paymentIntentService.createPaymentIntent(persistedOrder));
        }

        return responseDto;
    }

    /**
     * Updates an order's status based on a Stripe PaymentIntent response.
     */
    public Map<String, String> updateStatus(String intentId, String status) {
        try {
            PaymentIntent intent = PaymentIntent.retrieve(intentId);

            if (intent != null && "succeeded".equals(intent.getStatus())) {
                String associatedOrderId = intent.getMetadata().get("orderId");
                Order currentOrder = orderRepository.findById(UUID.fromString(associatedOrderId))
                        .orElseThrow(BadRequestException::new);

                Payment orderPayment = currentOrder.getPayment();
                orderPayment.setPaymentStatus(PaymentStatus.COMPLETED);
                orderPayment.setPaymentMethod(intent.getPaymentMethod());

                currentOrder.setPaymentMethod(intent.getPaymentMethod());
                currentOrder.setOrderStatus(OrderStatus.IN_PROGRESS);
                currentOrder.setPayment(orderPayment);

                Order updatedOrder = orderRepository.save(currentOrder);

                Map<String, String> responseMap = new HashMap<>();
                responseMap.put("orderId", String.valueOf(updatedOrder.getId()));
                return responseMap;
            } else {
                throw new IllegalArgumentException("Invalid PaymentIntent state");
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("PaymentIntent retrieval failed", ex);
        }
    }

    /**
     * Retrieves all orders for the specified user email.
     */
    public List<OrderDetails> getOrdersByUser(String userEmail) {
        User targetUser = (User) userDetailsService.loadUserByUsername(userEmail);
        List<Order> userOrders = orderRepository.findByUser(targetUser);

        return userOrders.stream().map(orderRecord -> OrderDetails.builder()
                .id(orderRecord.getId())
                .orderDate(orderRecord.getOrderDate())
                .orderStatus(orderRecord.getOrderStatus())
                .shipmentNumber(orderRecord.getShipmentTrackingNumber())
                .address(orderRecord.getAddress())
                .totalAmount(orderRecord.getTotalAmount())
                .orderItemList(extractItemDetails(orderRecord.getOrderItemList()))
                .expectedDeliveryDate(orderRecord.getExpectedDeliveryDate())
                .build()
        ).toList();
    }

    /**
     * Cancels an active order for the authenticated user.
     */
    public void cancelOrder(UUID orderId, Principal principal) {
        User requester = (User) userDetailsService.loadUserByUsername(principal.getName());
        Order orderToCancel = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (orderToCancel.getUser().getId().equals(requester.getId())) {
            orderToCancel.setOrderStatus(OrderStatus.CANCELLED);
            // logic to process refund would go here
            orderRepository.save(orderToCancel);
        } else {
            throw new RuntimeException("Unauthorized cancellation request");
        }
    }

    // --- Private Helper Methods ---

    private List<OrderItemDetail> extractItemDetails(List<OrderItem> items) {
        return items.stream().map(item -> OrderItemDetail.builder()
                .id(item.getId())
                .itemPrice(item.getItemPrice())
                .product(item.getProduct())
                .productVariantId(item.getProductVariantId())
                .quantity(item.getQuantity())
                .build()
        ).toList();
    }
}
