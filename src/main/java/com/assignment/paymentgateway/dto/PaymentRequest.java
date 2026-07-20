package com.assignment.paymentgateway.dto;

import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.validation.ValidPaymentRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ValidPaymentRequest
public class PaymentRequest {

    @NotNull(message = "Amount is mandatory.")
    @Positive(message = "Amount should be greater than zero.")
    private BigDecimal amount;

    @NotNull(message = "Currency is mandatory.")
    private Currency currency;

    @NotNull(message = "Payment Method is mandatory.")
    private PaymentMethod paymentMethod;

    @NotBlank(message = "Customer Name is mandatory.")
    private String customerName;

    @NotBlank(message = "Customer Email is mandatory.")
    @Email(message = "Invalid Email Address.")
    private String customerEmail;

    /**
     * Card Payment Fields
     */
    private String cardNumber;

    private String expiryDate;

    private String cvv;

    /**
     * UPI Payment
     */
    private String upiId;

    /**
     * Paypal Payment
     */
    private String paypalEmail;

}