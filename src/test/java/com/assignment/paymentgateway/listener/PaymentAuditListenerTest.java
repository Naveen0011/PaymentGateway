package com.assignment.paymentgateway.listener;

import com.assignment.paymentgateway.entity.PaymentTransaction;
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
class PaymentAuditListenerTest {

    @Mock
    private PaymentMetrics paymentMetrics;

    @InjectMocks
    private PaymentAuditListener listener;

    private PaymentCompletedEvent event;

    @BeforeEach
    void setUp() {

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setTransactionId("TXN123");

        event = new PaymentCompletedEvent(this, transaction);
    }

    @Test
    void shouldRecordAuditMetricWhenPaymentCompleted() {

        listener.handlePaymentCompleted(event);

        verify(paymentMetrics).recordPaymentSuccess();
    }
}