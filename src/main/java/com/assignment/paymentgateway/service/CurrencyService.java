package com.assignment.paymentgateway.service;

import com.assignment.paymentgateway.enums.Currency;

import java.math.BigDecimal;

public interface CurrencyService {

    /**
     * Converts amount from one currency to another.
     *
     * @param amount amount
     * @param from source currency
     * @param to target currency
     * @return converted amount
     */
    BigDecimal convert(BigDecimal amount,
                       Currency from,
                       Currency to);

}