package com.assignment.paymentgateway.integration.upi.dto;

import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class UpiAuthorizationResponse implements PaymentProviderResponse {

    private boolean successful;

    private String message;

    private String upiTransactionId;

    @Override
    public String getProviderReference() {
        return upiTransactionId;
    }

}