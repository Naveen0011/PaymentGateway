package com.assignment.paymentgateway.service;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.ExchangeRateClient;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@SpringBootTest
class ExchangeRateServiceCacheIT {

    @Autowired
    private ExchangeRateService exchangeRateService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private ExchangeRateClient exchangeRateClient;

    @BeforeEach
    void setUp() {

        // Clear cache before every test
        cacheManager.getCache("exchangeRates").clear();

        when(exchangeRateClient.getExchangeRate(
                Currency.USD,
                Currency.INR))
                .thenReturn(
                        ExchangeRateResponse.builder()
                                .exchangeRate(BigDecimal.valueOf(83.25))
                                .build());
    }

    @Test
    @DisplayName("Should fetch exchange rate only once due to cache")
    void shouldCacheExchangeRate() {

        ExchangeRateResponse first =
                exchangeRateService.getExchangeRate(
                        Currency.USD,
                        Currency.INR);

        ExchangeRateResponse second =
                exchangeRateService.getExchangeRate(
                        Currency.USD,
                        Currency.INR);

        assertEquals(
                BigDecimal.valueOf(83.25),
                first.getExchangeRate());

        assertEquals(
                BigDecimal.valueOf(83.25),
                second.getExchangeRate());

        verify(exchangeRateClient, times(1))
                .getExchangeRate(
                        Currency.USD,
                        Currency.INR);
    }

    @Test
    @DisplayName("Should cache different currency pairs separately")
    void shouldCacheDifferentCurrencyPairsSeparately() {

        when(exchangeRateClient.getExchangeRate(
                Currency.EUR,
                Currency.INR))
                .thenReturn(
                        ExchangeRateResponse.builder()
                                .exchangeRate(BigDecimal.valueOf(90.50))
                                .build());

        exchangeRateService.getExchangeRate(
                Currency.USD,
                Currency.INR);

        exchangeRateService.getExchangeRate(
                Currency.EUR,
                Currency.INR);

        exchangeRateService.getExchangeRate(
                Currency.USD,
                Currency.INR);

        exchangeRateService.getExchangeRate(
                Currency.EUR,
                Currency.INR);

        verify(exchangeRateClient, times(1))
                .getExchangeRate(
                        Currency.USD,
                        Currency.INR);

        verify(exchangeRateClient, times(1))
                .getExchangeRate(
                        Currency.EUR,
                        Currency.INR);
    }
}