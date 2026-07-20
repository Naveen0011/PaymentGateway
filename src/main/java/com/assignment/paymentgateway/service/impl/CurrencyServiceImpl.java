package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.integration.currency.dto.ExchangeRateResponse;
import com.assignment.paymentgateway.service.CurrencyService;
import com.assignment.paymentgateway.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
@RequiredArgsConstructor
public class CurrencyServiceImpl
        implements CurrencyService {

    private final ExchangeRateService exchangeRateService;

    @Override
    public BigDecimal convert(
            BigDecimal amount,
            Currency from,
            Currency to) {

        if (from == to) {
            return amount;
        }

        log.info(
                "Converting {} {} to {}",
                amount,
                from,
                to);

        ExchangeRateResponse response =
                exchangeRateService.getExchangeRate(
                        from,
                        to);

        BigDecimal convertedAmount =
                amount.multiply(response.getExchangeRate())
                        .setScale(
                                2,
                                RoundingMode.HALF_UP);

        log.info(
                "Converted Amount : {} {}",
                convertedAmount,
                to);

        return convertedAmount;
    }

}