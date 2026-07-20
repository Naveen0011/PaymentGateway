package com.assignment.paymentgateway.repository;

import com.assignment.paymentgateway.entity.PaymentTransaction;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PaymentTransactionRepositoryTest {

    @Autowired
    private PaymentTransactionRepository repository;

    @Test
    @DisplayName("Should find transaction by transaction id")
    void shouldFindTransactionByTransactionId() {

        PaymentTransaction transaction = PaymentTransaction.builder()
                .transactionId("TXN100001")
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .status(PaymentStatus.SUCCESS)
                .customerName("Naveen")
                .customerEmail("naveen@test.com")
                .statusMessage("Success")
                .build();

        repository.save(transaction);

        assertTrue(
                repository.findByTransactionId("TXN100001").isPresent());
    }

    @Test
    @DisplayName("Should return empty when transaction not found")
    void shouldReturnEmptyWhenTransactionNotFound() {

        assertTrue(
                repository.findByTransactionId("INVALID").isEmpty());
    }

    @Test
    @DisplayName("Should verify transaction exists")
    void shouldVerifyTransactionExists() {

        PaymentTransaction transaction = PaymentTransaction.builder()
                .transactionId("TXN200001")
                .amount(BigDecimal.valueOf(500))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.UPI)
                .status(PaymentStatus.SUCCESS)
                .customerName("Test")
                .customerEmail("test@test.com")
                .statusMessage("Success")
                .build();

        repository.save(transaction);

        assertTrue(
                repository.existsByTransactionId("TXN200001"));
    }

    @Test
    @DisplayName("Should return false when transaction does not exist")
    void shouldReturnFalseWhenTransactionDoesNotExist() {

        assertFalse(
                repository.existsByTransactionId("UNKNOWN"));
    }
}