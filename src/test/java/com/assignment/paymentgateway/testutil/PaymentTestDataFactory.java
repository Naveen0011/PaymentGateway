package com.assignment.paymentgateway.testutil;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.dto.PaymentResponse;
import com.assignment.paymentgateway.entity.PaymentTransaction;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.enums.PaymentStatus;
import com.assignment.paymentgateway.integration.bank.dto.BankAuthorizationResponse;

import java.math.BigDecimal;

public final class PaymentTestDataFactory {

    private PaymentTestDataFactory() {
    }

    public static PaymentRequest createCardRequest() {

        return PaymentRequest.builder()
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .customerName("Naveen")
                .customerEmail("naveen@gmail.com")
                .cardNumber("4111111111111111")
                .expiryDate("12/30")
                .cvv("123")
                .build();
    }

    public static PaymentRequest createUpiRequest() {

        return PaymentRequest.builder()
                .amount(BigDecimal.valueOf(500))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.UPI)
                .customerName("Naveen")
                .customerEmail("naveen@gmail.com")
                .upiId("naveen@oksbi")
                .build();
    }

    public static PaymentRequest createPaypalRequest() {

        return PaymentRequest.builder()
                .amount(BigDecimal.valueOf(250))
                .currency(Currency.USD)
                .paymentMethod(PaymentMethod.PAYPAL)
                .customerName("Naveen")
                .customerEmail("naveen@gmail.com")
                .paypalEmail("paypal@gmail.com")
                .build();
    }

    public static PaymentTransaction createTransaction() {

        return PaymentTransaction.builder()
                .transactionId("TXN100001")
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .customerName("Naveen")
                .customerEmail("naveen@gmail.com")
                .providerReference("AUTH12345")
                .bankReference("BANK12345")
                .status(PaymentStatus.SUCCESS)
                .statusMessage("Payment Successful")
                .build();
    }

    public static PaymentResponse createPaymentResponse() {

        return PaymentResponse.builder()
                .transactionId("TXN100001")
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .providerReference("AUTH12345")
                .status(PaymentStatus.SUCCESS)
                .message("Payment Successful")
                .build();
    }

    public static BankAuthorizationResponse createBankAuthorizationResponse() {

        return BankAuthorizationResponse.builder()
                .successful(true)
                .authorizationCode("AUTH12345")
                .bankReference("BANK12345")
                .message("Payment Authorized")
                .build();
    }

    public static PaymentTransaction createCancelledTransaction() {

        PaymentTransaction transaction = createTransaction();

        transaction.setStatus(PaymentStatus.CANCELLED);
        transaction.setStatusMessage("Payment Cancelled");

        return transaction;
    }

}