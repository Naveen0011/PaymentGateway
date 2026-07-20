package com.assignment.paymentgateway.service.provider;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.bank.BankClient;
import com.assignment.paymentgateway.integration.bank.dto.BankAuthorizationResponse;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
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
class CardPaymentProviderTest {

    @Mock
    private BankClient bankClient;

    @InjectMocks
    private CardPaymentProvider provider;

    private PaymentRequest request;

    @BeforeEach
    void setUp() {

        request = PaymentRequest.builder()
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .customerName("Naveen")
                .customerEmail("naveen@test.com")
                .cardNumber("4111111111111111")
                .expiryDate("12/30")
                .cvv("123")
                .build();
    }

    @Test
    @DisplayName("Should return CARD payment method")
    void shouldReturnCardPaymentMethod() {

        assertEquals(
                PaymentMethod.CARD,
                provider.getPaymentMethod());
    }

    @Test
    @DisplayName("Should delegate authorization to BankClient")
    void shouldDelegateAuthorizationToBankClient() {

        BankAuthorizationResponse bankResponse =
                BankAuthorizationResponse.builder()
                        .successful(true)
                        .authorizationCode("AUTH123")
                        .bankReference("BANK123")
                        .message("Approved")
                        .build();

        when(bankClient.authorize(request))
                .thenReturn(bankResponse);

        PaymentProviderResponse response =
                provider.process(request);

        assertNotNull(response);
        assertSame(bankResponse, response);

        verify(bankClient).authorize(request);
        verifyNoMoreInteractions(bankClient);
    }

}