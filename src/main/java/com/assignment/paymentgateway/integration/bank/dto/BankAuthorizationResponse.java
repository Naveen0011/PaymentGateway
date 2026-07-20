package com.assignment.paymentgateway.integration.bank.dto;

import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class BankAuthorizationResponse implements PaymentProviderResponse {

    private boolean successful;

    private String message;

    private String bankReference;

    private String authorizationCode;

    @Override
    public String getProviderReference() {
        return authorizationCode;
    }

    @Override
    public String getBankReference() {
        return bankReference;
    }

}