package com.assignment.paymentgateway.integration.upi;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.integration.upi.dto.UpiAuthorizationResponse;

public interface UpiGatewayClient {

    UpiAuthorizationResponse authorize(PaymentRequest request);

}