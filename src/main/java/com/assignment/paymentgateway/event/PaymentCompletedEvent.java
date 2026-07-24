package com.assignment.paymentgateway.event;

import com.assignment.paymentgateway.entity.PaymentTransaction;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PaymentCompletedEvent extends ApplicationEvent {

    private final PaymentTransaction paymentTransaction;

    public PaymentCompletedEvent(Object source,
                                 PaymentTransaction paymentTransaction) {
        super(source);
        this.paymentTransaction = paymentTransaction;
    }
}