package com.assignment.paymentgateway.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class CacheConfig {

    private final CacheProperties cacheProperties;

    @Bean
    public CacheManager cacheManager() {

        CaffeineCacheManager manager =
                new CaffeineCacheManager("exchangeRates");

        manager.setCaffeine(
                Caffeine.newBuilder()
                        .expireAfterWrite(
                                cacheProperties.getTtl())
                        .maximumSize(
                                cacheProperties.getMaximumSize()));

        return manager;
    }

}