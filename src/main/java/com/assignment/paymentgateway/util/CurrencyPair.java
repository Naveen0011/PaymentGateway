package com.assignment.paymentgateway.util;

import com.assignment.paymentgateway.enums.Currency;

/**
 * Represents a source and target currency pair.
 */
public record CurrencyPair(
        Currency from,
        Currency to
) {
}