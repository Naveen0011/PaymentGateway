package com.assignment.paymentgateway.service;

public interface TokenizationService {

    /**
     * Tokenizes card number.
     *
     * @param cardNumber card number
     * @return token
     */
    String tokenize(String cardNumber);

}