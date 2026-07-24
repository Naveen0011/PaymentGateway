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
public class PaymentAuditListener {

    private final PaymentMetrics paymentMetrics;

    @Async("paymentExecutor")
    @TransactionalEventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {

        paymentMetrics.recordPaymentSuccess();

        log.info("""
                ===============================
                PAYMENT AUDIT EVENT
                Transaction Id : {}
                Customer       : {}
                Amount         : {}
                Status         : {}
                ===============================
                """,
                event.getPaymentTransaction().getTransactionId(),
                event.getPaymentTransaction().getCustomerName(),
                event.getPaymentTransaction().getAmount(),
                event.getPaymentTransaction().getStatus());
    }
}