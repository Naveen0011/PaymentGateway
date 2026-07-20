package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.ExchangeRateClient;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceImplTest {

    @Mock
    private ExchangeRateClient exchangeRateClient;

    @InjectMocks
    private ExchangeRateServiceImpl exchangeRateService;

    @BeforeEach
    void setUp() {

        ExchangeRateResponse response =
                ExchangeRateResponse.builder()
                        .exchangeRate(BigDecimal.valueOf(83.25))
                        .build();

        when(exchangeRateClient.getExchangeRate(
                Currency.USD,
                Currency.INR))
                .thenReturn(response);
    }

    @Test
    void shouldFetchExchangeRate() {

        ExchangeRateResponse response =
                exchangeRateService.getExchangeRate(
                        Currency.USD,
                        Currency.INR);

        assertNotNull(response);
        assertEquals(
                BigDecimal.valueOf(83.25),
                response.getExchangeRate());

        verify(exchangeRateClient)
                .getExchangeRate(
                        Currency.USD,
                        Currency.INR);
    }
}