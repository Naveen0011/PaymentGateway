package com.assignment.paymentgateway.integration.payment;

/**
 * Common contract implemented by all payment provider responses.
 */
public interface PaymentProviderResponse {

    /**
     * Indicates whether the payment was approved.
     *
     * @return true if approved
     */
    boolean isSuccessful();

    /**
     * Provider-specific transaction reference.
     *
     * @return provider reference
     */
    String getProviderReference();

    /**
     * Response message from provider.
     *
     * @return message
     */
    String getMessage();

    default String getBankReference() {
        return null;
    }
}