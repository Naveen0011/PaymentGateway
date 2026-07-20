package com.assignment.paymentgateway.service.provider;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;

public interface PaymentProvider {

    PaymentMethod getPaymentMethod();

    PaymentProviderResponse process(PaymentRequest request);

}