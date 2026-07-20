package com.assignment.paymentgateway.exception;

public class UnsupportedPaymentMethodException extends RuntimeException {

    public UnsupportedPaymentMethodException(String paymentMethod) {
        super("Unsupported payment method : " + paymentMethod);
    }
}