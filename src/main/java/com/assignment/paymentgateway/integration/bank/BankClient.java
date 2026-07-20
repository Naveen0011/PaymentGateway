package com.assignment.paymentgateway.integration.bank;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.integration.bank.dto.BankAuthorizationResponse;

public interface BankClient {

    BankAuthorizationResponse authorize(PaymentRequest request);

}