package com.assignment.paymentgateway.integration.bank;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.bank.dto.BankAuthorizationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MockBankClientTest {

    private MockBankClient bankClient;

    @BeforeEach
    void setUp() {
        bankClient = new MockBankClient();
    }

    @Test
    @DisplayName("Should authorize card payment successfully")
    void shouldAuthorizePaymentSuccessfully() {

        PaymentRequest request = PaymentRequest.builder()
                .customerName("John Doe")
                .customerEmail("john.doe@test.com")
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .cardNumber("4111111111111111")
                .expiryDate("12/30")
                .cvv("123")
                .build();

        BankAuthorizationResponse response = bankClient.authorize(request);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.isSuccessful()).isTrue();

                    assertThat(r.getMessage())
                            .isEqualTo("Payment authorized successfully.");

                    assertThat(r.getBankReference())
                            .isNotBlank()
                            .startsWith("BANK-");

                    assertThat(r.getAuthorizationCode())
                            .isNotBlank()
                            .startsWith("AUTH-");
                });
    }
}