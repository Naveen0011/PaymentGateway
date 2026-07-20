package com.assignment.paymentgateway.service.provider;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import com.assignment.paymentgateway.integration.upi.UpiGatewayClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UpiPaymentProvider implements PaymentProvider {

    private final UpiGatewayClient upiGatewayClient;

    public UpiPaymentProvider(UpiGatewayClient upiGatewayClient) {
        this.upiGatewayClient = upiGatewayClient;
    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.UPI;
    }

    @Override
    public PaymentProviderResponse process(PaymentRequest request) {

        log.info("Processing UPI payment");

        return upiGatewayClient.authorize(request);
    }

}