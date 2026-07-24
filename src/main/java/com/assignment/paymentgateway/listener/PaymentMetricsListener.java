package com.assignment.paymentgateway.listener;

import com.assignment.paymentgateway.event.PaymentCompletedEvent;
import com.assignment.paymentgateway.monitoring.PaymentMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@RequiredArgsConstructor
@Component
@Slf4j
public class PaymentMetricsListener {

    private final PaymentMetrics paymentMetrics;

    @Async("paymentExecutor")
    @TransactionalEventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {

        var payment = event.getPaymentTransaction();

        log.info("Updating business metrics for TransactionId={}",
                payment.getTransactionId());


        paymentMetrics.recordPaymentSuccess();

    }

}
