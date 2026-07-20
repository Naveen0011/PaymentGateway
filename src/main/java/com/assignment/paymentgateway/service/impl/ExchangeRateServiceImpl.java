package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.ExchangeRateClient;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;
import com.assignment.paymentgateway.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateServiceImpl
        implements ExchangeRateService {

    private final ExchangeRateClient exchangeRateClient;

    @Override
    @Cacheable(
            value = "exchangeRates",
            key = "#from.name() + '-' + #to.name()"
    )
    public ExchangeRateResponse getExchangeRate(
            Currency from,
            Currency to) {

        log.info(
                "Cache MISS - Fetching exchange rate {} -> {}",
                from,
                to);

        return exchangeRateClient.getExchangeRate(
                from,
                to);
    }

}