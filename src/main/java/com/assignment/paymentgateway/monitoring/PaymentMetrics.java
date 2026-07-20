package com.assignment.paymentgateway.monitoring;

import com.assignment.paymentgateway.enums.PaymentMethod;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

import static com.assignment.paymentgateway.monitoring.MetricNames.*;

@Component
public class PaymentMetrics {

    private final Counter totalPayments;
    private final Counter successfulPayments;
    private final Counter failedPayments;

    @Getter
    private final Timer paymentProcessingTimer;

    private final Map<PaymentMethod, Counter> providerCounters =
            new EnumMap<>(PaymentMethod.class);

    public PaymentMetrics(MeterRegistry meterRegistry) {

        totalPayments = Counter.builder(PAYMENTS_TOTAL)
                .description("Total payment requests")
                .register(meterRegistry);

        successfulPayments = Counter.builder(PAYMENTS_SUCCESS)
                .description("Successful payment requests")
                .register(meterRegistry);

        failedPayments = Counter.builder(PAYMENTS_FAILED)
                .description("Failed payment requests")
                .register(meterRegistry);

        paymentProcessingTimer = Timer.builder(PAYMENTS_PROCESSING_TIME)
                .description("End-to-end payment processing time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);

        for (PaymentMethod method : PaymentMethod.values()) {

            providerCounters.put(
                    method,
                    Counter.builder(PAYMENTS_PROVIDER_CALLS)
                            .description("Number of calls to payment providers")
                            .tag("provider", method.name())
                            .register(meterRegistry));
        }
    }

    public void recordPaymentReceived() {
        totalPayments.increment();
    }

    public void recordPaymentSuccess() {
        successfulPayments.increment();
    }

    public void recordPaymentFailure() {
        failedPayments.increment();
    }

    public void recordProviderCall(PaymentMethod method) {

        Counter counter = providerCounters.get(method);

        if (counter != null) {
            counter.increment();
        }
    }

    public Timer.Sample startPaymentTimer() {
        return Timer.start();
    }

    public void stopPaymentTimer(Timer.Sample sample) {
        sample.stop(paymentProcessingTimer);
    }
}