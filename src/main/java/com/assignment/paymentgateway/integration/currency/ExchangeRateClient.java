package com.assignment.paymentgateway.integration.currency;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;

public interface ExchangeRateClient {

    ExchangeRateResponse getExchangeRate(
            Currency from,
            Currency to
    );

}