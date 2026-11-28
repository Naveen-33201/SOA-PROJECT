package com.klu.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import com.klu.dto.OrderStatusUpdateRequest;
import com.klu.dto.OrderTrackingResponse;
import com.klu.entity.Order;
import com.klu.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create a new order
    @PostMapping
    public Order createOrder(
            @RequestBody Order order,
            @RequestHeader("Authorization") String token) {

        return orderService.createOrder(order, token);
    }

    // Get only the logged-in user's orders
    @GetMapping("/my-orders")
    public List<Order> getMyOrders(
            @RequestHeader("Authorization") String token) {

        return orderService.getMyOrders(token);
    }

    // Get all orders
    // Later we will restrict this to PHARMACY
    @GetMapping
    public List<Order> getAllOrders() {

        return orderService.getAllOrders();
    }

    // Get order by ID
    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable Long id) {

        return orderService.getOrderById(id);
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(
            @PathVariable Long id,
            @RequestBody OrderStatusUpdateRequest request,
            Authentication authentication) {

        return orderService.updateStatus(id, request.getStatus(), authentication);
    }

    @GetMapping("/{id}/tracking")
    public OrderTrackingResponse getTracking(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return orderService.getTracking(id, token, authentication);
    }

    @DeleteMapping("/{id}")
    public String deleteOrder(@PathVariable Long id) {

        orderService.deleteOrder(id);

        return "Order deleted successfully";
    }
}