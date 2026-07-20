package com.assignment.paymentgateway.integration.upi;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.integration.upi.dto.UpiAuthorizationResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class MockUpiGatewayClient implements UpiGatewayClient {

    @Override
    @Retry(
            name = "upiProvider",
            fallbackMethod = "upiFallback")
    @CircuitBreaker(
            name = "upiProvider",
            fallbackMethod = "upiFallback")
    public UpiAuthorizationResponse authorize(PaymentRequest request) {

        log.info("Authorizing payment with Mock UPI.");

        return UpiAuthorizationResponse.builder()
                .successful(true)
                .message("Payment authorized successfully.")
                .upiTransactionId("UPI-" + UUID.randomUUID())
                .build();
    }

    private UpiAuthorizationResponse upiFallback(
            PaymentRequest request,
            Exception ex) {

        log.error("Mock UPI is unavailable. Falling back.", ex);

        return UpiAuthorizationResponse.builder()
                .successful(false)
                .message("UPI provider is temporarily unavailable.")
                .build();
    }

}