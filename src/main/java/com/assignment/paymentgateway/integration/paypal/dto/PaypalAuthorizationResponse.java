package com.assignment.paymentgateway.integration.paypal.dto;

import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class PaypalAuthorizationResponse implements PaymentProviderResponse {

    private boolean successful;

    private String message;

    private String paypalTransactionId;

    @Override
    public String getProviderReference() {
        return paypalTransactionId;
    }

}