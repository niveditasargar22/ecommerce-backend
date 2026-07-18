package com.nivedita.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.nivedita.ecommerce.dto.request.PaymentRequest;
import com.nivedita.ecommerce.dto.response.PaymentResponse;
import com.nivedita.ecommerce.entity.Order;
import com.nivedita.ecommerce.entity.Payment;
import com.nivedita.ecommerce.enums.PaymentStatus;
import com.nivedita.ecommerce.exception.OrderNotFoundException;
import com.nivedita.ecommerce.exception.PaymentNotFoundException;
import com.nivedita.ecommerce.repository.OrderRepository;
import com.nivedita.ecommerce.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // ==========================
    // Make Payment
    // ==========================

    public PaymentResponse makePayment(
            PaymentRequest request) {

        Order order =
                orderRepository.findById(request.getOrderId())
                        .orElseThrow(() ->
                                new OrderNotFoundException(
                                        "Order not found"));

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(request.getPaymentMethod());

        // Temporary Simulation
        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        payment.setPaymentDate(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        PaymentResponse response =
                new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(order.getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDate(payment.getPaymentDate());
        response.setMessage("Payment completed successfully.");

        return response;
    }

    // ==========================
    // Get All Payments
    // ==========================

    public List<PaymentResponse> getPayments() {

        List<Payment> payments =
                paymentRepository.findAll();

        List<PaymentResponse> responses =
                new ArrayList<>();

        for (Payment payment : payments) {

            PaymentResponse response =
                    new PaymentResponse();

            response.setPaymentId(payment.getId());
            response.setOrderId(payment.getOrder().getId());
            response.setAmount(payment.getAmount());
            response.setPaymentMethod(payment.getPaymentMethod());
            response.setPaymentStatus(payment.getPaymentStatus());
            response.setPaymentDate(payment.getPaymentDate());

            responses.add(response);
        }

        return responses;
    }

    // ==========================
    // Get Payment By Id
    // ==========================

    public PaymentResponse getPaymentById(Long id) {

        Payment payment =
                paymentRepository.findById(id)
                        .orElseThrow(() ->
                                new PaymentNotFoundException(
                                        "Payment not found"));

        PaymentResponse response =
                new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }
}