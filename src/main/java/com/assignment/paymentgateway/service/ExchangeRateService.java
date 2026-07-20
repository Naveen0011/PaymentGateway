package com.assignment.paymentgateway.service;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;

public interface ExchangeRateService {

    ExchangeRateResponse getExchangeRate(
            Currency from,
            Currency to);

}