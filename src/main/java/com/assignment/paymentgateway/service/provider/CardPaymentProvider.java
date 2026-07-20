package com.assignment.paymentgateway.service.provider;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.integration.bank.BankClient;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProvider implements PaymentProvider {

    private final BankClient bankClient;

    public CardPaymentProvider(BankClient bankClient) {
        this.bankClient = bankClient;
    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.CARD;
    }

    @Override
    public PaymentProviderResponse process(PaymentRequest request) {

        log.info("Processing CARD payment");

        return bankClient.authorize(request);
    }

}