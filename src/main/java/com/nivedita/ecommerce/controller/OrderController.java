package com.nivedita.ecommerce.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.response.OrderResponse;
import com.nivedita.ecommerce.service.OrderService;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public OrderResponse placeOrder() {

        return orderService.placeOrder();
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public OrderResponse getOrderById(
            @PathVariable Long id) {

        return orderService.getOrderById(id);
    }
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('USER')")
    public OrderResponse cancelOrder(
            @PathVariable Long id) {

        return orderService.cancelOrder(id);
    }

}