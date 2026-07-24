package com.assignment.paymentgateway.listener;

import com.assignment.paymentgateway.event.PaymentCompletedEvent;
import com.assignment.paymentgateway.monitoring.PaymentMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentNotificationListener {

    private final PaymentMetrics paymentMetrics;

    @Async("paymentExecutor")
    @TransactionalEventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {

        var payment = event.getPaymentTransaction();

        paymentMetrics.recordProviderCall(
                event.getPaymentTransaction().getPaymentMethod());

        log.info("""
                ===============================
                PAYMENT NOTIFICATION EVENT
                Sending payment confirmation
                Transaction : {}
                Customer    : {}
                Email       : {}
                ===============================
                """,
                payment.getTransactionId(),
                payment.getCustomerName(),
                payment.getCustomerEmail());
    }


}