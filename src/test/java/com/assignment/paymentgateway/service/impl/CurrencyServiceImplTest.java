package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;
import com.assignment.paymentgateway.service.ExchangeRateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceImplTest {

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private CurrencyServiceImpl currencyService;

    private ExchangeRateResponse exchangeRateResponse;

    @BeforeEach
    void setUp() {

        exchangeRateResponse = ExchangeRateResponse.builder()
                .exchangeRate(BigDecimal.valueOf(83.25))
                .build();
    }

    @Test
    @DisplayName("Should return same amount when currencies are identical")
    void shouldReturnSameAmountWhenCurrenciesAreSame() {

        BigDecimal amount = currencyService.convert(
                BigDecimal.valueOf(100),
                Currency.INR,
                Currency.INR);

        assertEquals(
                BigDecimal.valueOf(100),
                amount);

        verifyNoInteractions(exchangeRateService);
    }

    @Test
    @DisplayName("Should convert USD to INR")
    void shouldConvertUsdToInr() {

        when(exchangeRateService.getExchangeRate(
                Currency.USD,
                Currency.INR))
                .thenReturn(exchangeRateResponse);

        BigDecimal amount = currencyService.convert(
                BigDecimal.valueOf(10),
                Currency.USD,
                Currency.INR);

        assertEquals(
                0,
                BigDecimal.valueOf(832.50).compareTo(amount));

        verify(exchangeRateService)
                .getExchangeRate(
                        Currency.USD,
                        Currency.INR);

        verifyNoMoreInteractions(exchangeRateService);
    }

    @Test
    @DisplayName("Should round converted amount")
    void shouldRoundConvertedAmount() {

        ExchangeRateResponse response = ExchangeRateResponse.builder()
                .exchangeRate(BigDecimal.valueOf(82.56789))
                .build();

        when(exchangeRateService.getExchangeRate(
                Currency.USD,
                Currency.INR))
                .thenReturn(response);

        BigDecimal amount = currencyService.convert(
                BigDecimal.ONE,
                Currency.USD,
                Currency.INR);

        assertEquals(
                0,
                BigDecimal.valueOf(82.57).compareTo(amount));

        verify(exchangeRateService)
                .getExchangeRate(
                        Currency.USD,
                        Currency.INR);

        verifyNoMoreInteractions(exchangeRateService);
    }
}