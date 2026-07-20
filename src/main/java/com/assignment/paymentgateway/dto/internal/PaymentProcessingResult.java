package com.assignment.paymentgateway.dto.internal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentProcessingResult {

    private boolean successful;

    private String bankReference;

    private String providerReference;

    private String message;
}