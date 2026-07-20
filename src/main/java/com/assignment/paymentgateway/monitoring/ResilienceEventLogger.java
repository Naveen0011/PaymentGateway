package com.assignment.paymentgateway.monitoring;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResilienceEventLogger {

    private final RetryRegistry retryRegistry;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @PostConstruct
    public void registerEventConsumers() {

        registerRetryEvents();
        registerCircuitBreakerEvents();
    }

    private void registerRetryEvents() {

        retryRegistry.getAllRetries().forEach(retry ->

                retry.getEventPublisher()

                        .onRetry(event ->
                                log.warn(
                                        "Retry [{}] - Attempt #{} due to {}",
                                        event.getName(),
                                        event.getNumberOfRetryAttempts(),
                                        event.getLastThrowable() != null
                                                ? event.getLastThrowable().getMessage()
                                                : "Unknown"))
        );
    }

    private void registerCircuitBreakerEvents() {

        circuitBreakerRegistry.getAllCircuitBreakers().forEach(circuitBreaker ->

                circuitBreaker.getEventPublisher()

                        .onStateTransition(event ->
                                log.info(
                                        "CircuitBreaker [{}] changed state: {} -> {}",
                                        event.getCircuitBreakerName(),
                                        event.getStateTransition().getFromState(),
                                        event.getStateTransition().getToState()))

                        .onFailureRateExceeded(event ->
                                log.warn(
                                        "CircuitBreaker [{}] failure rate exceeded: {}%",
                                        event.getCircuitBreakerName(),
                                        event.getFailureRate()))

                        .onCallNotPermitted(event ->
                                log.warn(
                                        "CircuitBreaker [{}] rejected a call because it is OPEN",
                                        event.getCircuitBreakerName())));
    }
}