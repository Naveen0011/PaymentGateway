package com.assignment.paymentgateway.controller;

import com.assignment.paymentgateway.api.ApiResponse;
import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.dto.PaymentResponse;
import com.assignment.paymentgateway.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(
        name = "Payment Gateway",
        description = "APIs for Processing and Managing Payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(
            summary = "Process Payment",
            description = "Processes a payment using Card, UPI or PayPal.")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                paymentService.processPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<PaymentResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }

    @GetMapping("/{transactionId}")
    @Operation(
            summary = "Get Payment",
            description = "Retrieve payment details using transaction id.")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
            @PathVariable String transactionId) {

        PaymentResponse response =
                paymentService.getTransaction(transactionId);

        return ResponseEntity.ok(
                ApiResponse.<PaymentResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }

    @GetMapping
    @Operation(
            summary = "Get All Payments",
            description = "Retrieve all payment transactions.")
    public ResponseEntity<ApiResponse<?>> getAllPayments() {

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .data(paymentService.getAllTransactions())
                        .build());
    }

    @PostMapping("/{transactionId}/cancel")
    @Operation(
            summary = "Cancel Payment",
            description = "Cancels an existing payment transaction.")
    public ResponseEntity<ApiResponse<String>> cancelPayment(
            @PathVariable String transactionId) {

        paymentService.cancelPayment(transactionId);

        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .success(true)
                        .data("Payment cancelled successfully.")
                        .build());
    }
}