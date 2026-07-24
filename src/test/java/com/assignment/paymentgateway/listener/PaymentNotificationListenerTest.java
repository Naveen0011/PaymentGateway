package com.assignment.paymentgateway.listener;

import com.assignment.paymentgateway.entity.PaymentTransaction;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.event.PaymentCompletedEvent;
import com.assignment.paymentgateway.monitoring.PaymentMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentNotificationListenerTest {

    @Mock
    private PaymentMetrics paymentMetrics;

    @InjectMocks
    private PaymentNotificationListener listener;

    private PaymentCompletedEvent event;

    @BeforeEach
    void setUp() {

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setTransactionId("TXN123");
        transaction.setPaymentMethod(PaymentMethod.CARD);

        event = new PaymentCompletedEvent(this, transaction);
    }

    @Test
    void shouldRecordProviderMetricWhenNotificationProcessed() {

        listener.handlePaymentCompleted(event);

        verify(paymentMetrics)
                .recordProviderCall(PaymentMethod.CARD);
    }
}