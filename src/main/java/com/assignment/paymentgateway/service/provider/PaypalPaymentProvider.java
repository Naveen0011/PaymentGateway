package com.assignment.paymentgateway.service.provider;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import com.assignment.paymentgateway.integration.paypal.PaypalClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PaypalPaymentProvider implements PaymentProvider {

    private final PaypalClient paypalClient;

    public PaypalPaymentProvider(PaypalClient paypalClient) {
        this.paypalClient = paypalClient;
    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.PAYPAL;
    }

    @Override
    public PaymentProviderResponse process(PaymentRequest request) {

        log.info("Processing PayPal payment");

        return paypalClient.authorize(request);
    }

}