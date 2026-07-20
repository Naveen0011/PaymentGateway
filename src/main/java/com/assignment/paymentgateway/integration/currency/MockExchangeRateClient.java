package com.assignment.paymentgateway.integration.currency;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.exception.CurrencyConversionException;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;
import com.assignment.paymentgateway.util.CurrencyPair;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Mock implementation of ExchangeRateClient.
 * Simulates an external currency exchange provider.
 */
@Component
@Slf4j
public class MockExchangeRateClient implements ExchangeRateClient {

    private static final Map<CurrencyPair, BigDecimal> EXCHANGE_RATES =
            Map.of(
                    new CurrencyPair(Currency.INR, Currency.INR), BigDecimal.ONE,

                    new CurrencyPair(Currency.USD, Currency.INR), new BigDecimal("83.20"),

                    new CurrencyPair(Currency.EUR, Currency.INR), new BigDecimal("91.50"),

                    new CurrencyPair(Currency.GBP, Currency.INR), new BigDecimal("106.80")
            );

    @Override
    public ExchangeRateResponse getExchangeRate(
            Currency from,
            Currency to) {

        log.info("Fetching exchange rate from {} to {}", from, to);

        BigDecimal exchangeRate =
                EXCHANGE_RATES.get(new CurrencyPair(from, to));

        if (exchangeRate == null) {
            throw new CurrencyConversionException(
                    String.format(
                            "Exchange rate not configured for %s -> %s",
                            from,
                            to
                    )
            );
        }

        return ExchangeRateResponse.builder()
                .successful(true)
                .message("Exchange rate fetched successfully")
                .exchangeRate(exchangeRate)
                .build();
    }

}