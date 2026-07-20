package com.assignment.paymentgateway.factory;

import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.service.provider.PaymentProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentProcessorFactoryTest {

    private PaymentProvider cardProvider;
    private PaymentProvider upiProvider;
    private PaymentProvider paypalProvider;

    private PaymentProcessorFactory factory;

    @BeforeEach
    void setUp() {

        cardProvider = mock(PaymentProvider.class);
        upiProvider = mock(PaymentProvider.class);
        paypalProvider = mock(PaymentProvider.class);

        when(cardProvider.getPaymentMethod())
                .thenReturn(PaymentMethod.CARD);

        when(upiProvider.getPaymentMethod())
                .thenReturn(PaymentMethod.UPI);

        when(paypalProvider.getPaymentMethod())
                .thenReturn(PaymentMethod.PAYPAL);

        factory = new PaymentProcessorFactory(
                List.of(
                        cardProvider,
                        upiProvider,
                        paypalProvider));
    }

    @Test
    @DisplayName("Should return CARD payment provider")
    void shouldReturnCardProcessor() {

        PaymentProvider provider = factory.getProcessor(PaymentMethod.CARD);

        assertNotNull(provider);
        assertSame(cardProvider, provider);
    }

    @Test
    @DisplayName("Should return UPI payment provider")
    void shouldReturnUpiProcessor() {

        PaymentProvider provider = factory.getProcessor(PaymentMethod.UPI);

        assertNotNull(provider);
        assertSame(upiProvider, provider);
    }

    @Test
    @DisplayName("Should return PAYPAL payment provider")
    void shouldReturnPaypalProcessor() {

        PaymentProvider provider = factory.getProcessor(PaymentMethod.PAYPAL);

        assertNotNull(provider);
        assertSame(paypalProvider, provider);
    }

    @Test
    @DisplayName("Should throw exception for unsupported payment method")
    void shouldThrowExceptionForUnsupportedPaymentMethod() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> factory.getProcessor(null));

        assertEquals(
                "Unsupported payment method : null",
                exception.getMessage());
    }

    @Test
    @DisplayName("Should invoke getPaymentMethod once for each provider during initialization")
    void shouldInitializeProcessorMap() {

        verify(cardProvider, times(1)).getPaymentMethod();
        verify(upiProvider, times(1)).getPaymentMethod();
        verify(paypalProvider, times(1)).getPaymentMethod();

        verifyNoMoreInteractions(
                cardProvider,
                upiProvider,
                paypalProvider);
    }
}