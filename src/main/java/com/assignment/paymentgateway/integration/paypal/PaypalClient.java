package com.assignment.paymentgateway.integration.paypal;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.integration.paypal.dto.PaypalAuthorizationResponse;

public interface PaypalClient {

    PaypalAuthorizationResponse authorize(PaymentRequest request);

}