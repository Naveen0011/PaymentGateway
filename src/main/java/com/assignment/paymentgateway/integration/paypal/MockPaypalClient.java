package com.assignment.paymentgateway.integration.paypal;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.integration.paypal.dto.PaypalAuthorizationResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class MockPaypalClient implements PaypalClient {

    @Override
    @Retry(
            name = "paypalProvider",
            fallbackMethod = "paypalFallback")
    @CircuitBreaker(
            name = "paypalProvider",
            fallbackMethod = "paypalFallback")
    public PaypalAuthorizationResponse authorize(PaymentRequest request) {

        log.info("Authorizing payment with Mock PayPal.");

        return PaypalAuthorizationResponse.builder()
                .successful(true)
                .message("Payment authorized successfully.")
                .paypalTransactionId("PAYPAL-" + UUID.randomUUID())
                .build();
    }

    private PaypalAuthorizationResponse paypalFallback(
            PaymentRequest request,
            Exception ex) {

        log.error("Mock PayPal is unavailable. Falling back.", ex);

        return PaypalAuthorizationResponse.builder()
                .successful(false)
                .message("PayPal provider is temporarily unavailable.")
                .build();
    }
}