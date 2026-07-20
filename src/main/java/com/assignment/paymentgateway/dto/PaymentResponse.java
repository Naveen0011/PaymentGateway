package com.assignment.paymentgateway.dto;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private String transactionId;

    private PaymentStatus status;

    private BigDecimal amount;

    private Currency currency;

    private PaymentMethod paymentMethod;

    private String providerReference;

    /**
     * Status message returned to client.
     */
    private String message;

}