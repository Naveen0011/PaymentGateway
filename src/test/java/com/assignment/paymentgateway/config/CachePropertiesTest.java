package com.assignment.paymentgateway.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class CachePropertiesTest {

    @Test
    void shouldSetProperties() {

        CacheProperties properties =
                new CacheProperties();

        properties.setMaximumSize(500);
        properties.setTtl(Duration.ofMinutes(45));

        assertEquals(
                500,
                properties.getMaximumSize());

        assertEquals(
                Duration.ofMinutes(45),
                properties.getTtl());
    }

    @Test
    void shouldHaveDefaultValues() {

        CacheProperties properties =
                new CacheProperties();

        assertEquals(
                Duration.ofMinutes(30),
                properties.getTtl());

        assertEquals(
                100,
                properties.getMaximumSize());
    }
}