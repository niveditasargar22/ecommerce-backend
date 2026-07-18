package com.nivedita.ecommerce.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.request.PaymentRequest;
import com.nivedita.ecommerce.dto.response.PaymentResponse;
import com.nivedita.ecommerce.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public PaymentResponse makePayment(
            @Valid @RequestBody PaymentRequest request) {

        return paymentService.makePayment(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public List<PaymentResponse> getPayments() {

        return paymentService.getPayments();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public PaymentResponse getPaymentById(
            @PathVariable Long id) {

        return paymentService.getPaymentById(id);
    }
}