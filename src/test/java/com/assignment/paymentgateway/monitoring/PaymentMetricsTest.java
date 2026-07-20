package com.assignment.paymentgateway.monitoring;

import com.assignment.paymentgateway.enums.PaymentMethod;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.assignment.paymentgateway.monitoring.MetricNames.*;
import static org.assertj.core.api.Assertions.assertThat;

class PaymentMetricsTest {

    private SimpleMeterRegistry meterRegistry;
    private PaymentMetrics paymentMetrics;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        paymentMetrics = new PaymentMetrics(meterRegistry);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("counterMetrics")
    void shouldRecordCounters(
            String metricName,
            Consumer<PaymentMetrics> recorder) {

        recorder.accept(paymentMetrics);

        double count = meterRegistry
                .get(metricName)
                .counter()
                .count();

        assertThat(count).isEqualTo(1.0);
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> counterMetrics() {

        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(
                        PAYMENTS_TOTAL,
                        (Consumer<PaymentMetrics>) PaymentMetrics::recordPaymentReceived),

                org.junit.jupiter.params.provider.Arguments.of(
                        PAYMENTS_SUCCESS,
                        (Consumer<PaymentMetrics>) PaymentMetrics::recordPaymentSuccess),

                org.junit.jupiter.params.provider.Arguments.of(
                        PAYMENTS_FAILED,
                        (Consumer<PaymentMetrics>) PaymentMetrics::recordPaymentFailure)
        );
    }

    @ParameterizedTest
    @EnumSource(PaymentMethod.class)
    void shouldRecordProviderCall(PaymentMethod method) {

        paymentMetrics.recordProviderCall(method);

        double count = meterRegistry
                .get(PAYMENTS_PROVIDER_CALLS)
                .tag("provider", method.name())
                .counter()
                .count();

        assertThat(count).isEqualTo(1.0);
    }

    @Test
    void shouldRecordPaymentProcessingTime() {

        Timer.Sample sample = paymentMetrics.startPaymentTimer();

        paymentMetrics.stopPaymentTimer(sample);

        Timer timer = meterRegistry
                .get(PAYMENTS_PROCESSING_TIME)
                .timer();

        assertThat(timer.count()).isEqualTo(1);
        assertThat(timer.totalTime(TimeUnit.MILLISECONDS))
                .isGreaterThanOrEqualTo(0);
    }
}