package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.service.TokenizationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class TokenizationServiceImpl implements TokenizationService {

    @Override
    public String tokenize(String cardNumber) {

        if (cardNumber == null || cardNumber.isBlank()) {
            return null;
        }

        log.info("Tokenizing card ending with {}",
                cardNumber.substring(cardNumber.length() - 4));

        return "TKN-"
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase();
    }

}