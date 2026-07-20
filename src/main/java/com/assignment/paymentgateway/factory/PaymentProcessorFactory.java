package com.assignment.paymentgateway.factory;

import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.service.provider.PaymentProvider;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentProcessorFactory {

    private final Map<PaymentMethod, PaymentProvider> processors =
            new EnumMap<>(PaymentMethod.class);

    public PaymentProcessorFactory(List<PaymentProvider> processorList) {

        processorList.forEach(processor ->
                processors.put(processor.getPaymentMethod(), processor));
    }

    public PaymentProvider getProcessor(PaymentMethod paymentMethod) {

        PaymentProvider processor = processors.get(paymentMethod);

        if (processor == null) {
            throw new IllegalArgumentException(
                    "Unsupported payment method : " + paymentMethod);
        }

        return processor;
    }
}