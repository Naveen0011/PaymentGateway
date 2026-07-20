package com.assignment.paymentgateway.integration.paypal;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.paypal.dto.PaypalAuthorizationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MockPaypalClientTest {

    private MockPaypalClient paypalClient;

    @BeforeEach
    void setUp() {
        paypalClient = new MockPaypalClient();
    }

    @Test
    @DisplayName("Should authorize PayPal payment successfully")
    void shouldAuthorizePaymentSuccessfully() {

        PaymentRequest request = PaymentRequest.builder()
                .customerName("John Doe")
                .customerEmail("john.doe@test.com")
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.PAYPAL)
                .paypalEmail("john.doe@paypal.com")
                .build();

        PaypalAuthorizationResponse response = paypalClient.authorize(request);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.isSuccessful()).isTrue();

                    assertThat(r.getMessage())
                            .isEqualTo("Payment authorized successfully.");

                    assertThat(r.getPaypalTransactionId())
                            .isNotBlank()
                            .startsWith("PAYPAL-");
                });
    }
}