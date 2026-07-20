package com.assignment.paymentgateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class CacheConfigTest {

    @Test
    void shouldCreateCacheManager() {

        CacheProperties properties =
                new CacheProperties();

        properties.setTtl(Duration.ofMinutes(30));
        properties.setMaximumSize(100);

        CacheConfig config =
                new CacheConfig(properties);

        CacheManager manager =
                config.cacheManager();

        assertNotNull(manager);

        assertTrue(
                manager instanceof CaffeineCacheManager);

        assertNotNull(
                manager.getCache("exchangeRates"));
    }
}