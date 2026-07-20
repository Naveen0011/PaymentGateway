package com.assignment.paymentgateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "cache.exchange-rate")
public class CacheProperties {

    /**
     * Cache Time-To-Live.
     */
    private Duration ttl = Duration.ofMinutes(30);

    /**
     * Maximum cache entries.
     */
    private long maximumSize = 100;

}