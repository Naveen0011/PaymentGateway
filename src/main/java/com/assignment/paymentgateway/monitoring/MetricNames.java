package com.assignment.paymentgateway.monitoring;

public final class MetricNames {

    private MetricNames() {
    }

    public static final String PAYMENTS_TOTAL = "payments.total";

    public static final String PAYMENTS_SUCCESS = "payments.success";

    public static final String PAYMENTS_FAILED = "payments.failed";

    public static final String PAYMENTS_PROVIDER_CALLS = "payments.provider.calls";

    public static final String PAYMENTS_PROCESSING_TIME = "payments.processing.time";
}