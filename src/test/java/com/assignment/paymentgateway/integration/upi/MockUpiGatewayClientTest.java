package com.assignment.paymentgateway.integration.upi;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.upi.dto.UpiAuthorizationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MockUpiGatewayClientTest {

    private MockUpiGatewayClient upiGatewayClient;

    @BeforeEach
    void setUp() {
        upiGatewayClient = new MockUpiGatewayClient();
    }

    @Test
    @DisplayName("Should authorize UPI payment successfully")
    void shouldAuthorizePaymentSuccessfully() {

        PaymentRequest request = PaymentRequest.builder()
                .customerName("John Doe")
                .customerEmail("john.doe@test.com")
                .amount(BigDecimal.valueOf(500))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.UPI)
                .upiId("john@ybl")
                .build();

        UpiAuthorizationResponse response = upiGatewayClient.authorize(request);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.isSuccessful()).isTrue();

                    assertThat(r.getMessage())
                            .isEqualTo("Payment authorized successfully.");

                    assertThat(r.getUpiTransactionId())
                            .isNotBlank()
                            .startsWith("UPI-");
                });
    }
}