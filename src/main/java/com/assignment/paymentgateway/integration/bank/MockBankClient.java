package com.assignment.paymentgateway.integration.bank;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.integration.bank.dto.BankAuthorizationResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class MockBankClient implements BankClient {

    @Override
    @Retry(
            name = "cardProvider",
            fallbackMethod = "bankFallback")
    @CircuitBreaker(
            name = "cardProvider",
            fallbackMethod = "bankFallback")
    public BankAuthorizationResponse authorize(PaymentRequest request) {

        log.info("Authorizing payment with mock bank.");

        return BankAuthorizationResponse.builder()
                .successful(true)
                .message("Payment authorized successfully.")
                .bankReference("BANK-" + UUID.randomUUID())
                .authorizationCode("AUTH-" + UUID.randomUUID())
                .build();
    }

    private BankAuthorizationResponse bankFallback(
            PaymentRequest request,
            Exception ex) {

        log.error("Card provider unavailable.", ex);

        return BankAuthorizationResponse.builder()
                .successful(false)
                .message("Card provider is temporarily unavailable.")
                .build();
    }
}