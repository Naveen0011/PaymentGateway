package com.assignment.paymentgateway.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenizationServiceImplTest {

    private final TokenizationServiceImpl tokenizationService =
            new TokenizationServiceImpl();

    @Test
    @DisplayName("Should tokenize card successfully")
    void shouldTokenizeCardSuccessfully() {

        String token =
                tokenizationService.tokenize(
                        "4111111111111111");

        assertNotNull(token);

        assertTrue(
                token.startsWith("TKN-"));

        assertEquals(
                20,
                token.length());
    }

    @Test
    @DisplayName("Should generate unique token")
    void shouldGenerateUniqueToken() {

        String token1 =
                tokenizationService.tokenize(
                        "4111111111111111");

        String token2 =
                tokenizationService.tokenize(
                        "4111111111111111");

        assertNotEquals(
                token1,
                token2);
    }

    @Test
    @DisplayName("Should return null for null card")
    void shouldReturnNullForNullCard() {

        assertNull(
                tokenizationService.tokenize(null));
    }

    @Test
    @DisplayName("Should return null for blank card")
    void shouldReturnNullForBlankCard() {

        assertNull(
                tokenizationService.tokenize(" "));
    }

    @Test
    @DisplayName("Should return null for empty card")
    void shouldReturnNullForEmptyCard() {

        assertNull(
                tokenizationService.tokenize(""));
    }
}