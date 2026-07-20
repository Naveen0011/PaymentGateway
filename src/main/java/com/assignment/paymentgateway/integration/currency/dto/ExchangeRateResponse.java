package com.assignment.paymentgateway.integration.currency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response returned by currency exchange provider.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateResponse {

    /**
     * Indicates whether the exchange rate lookup succeeded.
     */
    private boolean successful;

    /**
     * Response message.
     */
    private String message;

    /**
     * Exchange rate.
     */
    private BigDecimal exchangeRate;
}