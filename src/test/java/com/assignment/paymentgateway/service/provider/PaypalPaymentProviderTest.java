package com.assignment.paymentgateway.service.provider;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import com.assignment.paymentgateway.integration.paypal.PaypalClient;
import com.assignment.paymentgateway.integration.paypal.dto.PaypalAuthorizationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaypalPaymentProviderTest {

    @Mock
    private PaypalClient paypalClient;

    @InjectMocks
    private PaypalPaymentProvider provider;

    private PaymentRequest request;

    @BeforeEach
    void setUp() {

        request = PaymentRequest.builder()
                .amount(BigDecimal.valueOf(1500))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.PAYPAL)
                .customerName("Naveen")
                .customerEmail("naveen@test.com")
                .paypalEmail("naveen@paypal.com")
                .build();
    }

    @Test
    @DisplayName("Should return PAYPAL payment method")
    void shouldReturnPaypalPaymentMethod() {

        assertEquals(
                PaymentMethod.PAYPAL,
                provider.getPaymentMethod());
    }

    @Test
    @DisplayName("Should delegate payment to PaypalClient")
    void shouldDelegatePaymentToPaypalClient() {

        PaypalAuthorizationResponse response =
                PaypalAuthorizationResponse.builder()
                        .successful(true)
                        .paypalTransactionId("PAYPAL123")
                        .message("Payment Successful")
                        .build();

        when(paypalClient.authorize(request))
                .thenReturn(response);

        PaymentProviderResponse result =
                provider.process(request);

        assertNotNull(result);
        assertSame(response, result);

        verify(paypalClient).authorize(request);
        verifyNoMoreInteractions(paypalClient);
    }
}