package com.assignment.paymentgateway.validation;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentRequestValidatorTest {

    private PaymentRequestValidator validator;

    private ConstraintValidatorContext context;
    private ConstraintValidatorContext.ConstraintViolationBuilder builder;
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext node;

    @BeforeEach
    void setUp() {

        validator = new PaymentRequestValidator();

        context = mock(ConstraintValidatorContext.class);
        builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        node = mock(ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext.class);

        when(context.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(builder);

        when(builder.addPropertyNode(anyString()))
                .thenReturn(node);

        when(node.addConstraintViolation())
                .thenReturn(context);
    }

    private PaymentRequest baseRequest() {

        return PaymentRequest.builder()
                .amount(java.math.BigDecimal.TEN)
                .currency(Currency.INR)
                .customerName("Naveen")
                .customerEmail("abc@test.com")
                .build();
    }

    @Test
    void shouldReturnTrueWhenRequestIsNull() {

        assertTrue(
                validator.isValid(null, context));
    }

    @Test
    void shouldReturnTrueWhenPaymentMethodIsNull() {

        PaymentRequest request = baseRequest();

        assertTrue(
                validator.isValid(request, context));
    }

    @Test
    void shouldValidateCardSuccessfully() {

        PaymentRequest request = baseRequest();

        request.setPaymentMethod(PaymentMethod.CARD);
        request.setCardNumber("4111111111111111");
        request.setExpiryDate("12/30");
        request.setCvv("123");

        assertTrue(
                validator.isValid(request, context));
    }

    @Test
    void shouldFailCardValidation() {

        PaymentRequest request = baseRequest();

        request.setPaymentMethod(PaymentMethod.CARD);

        assertFalse(
                validator.isValid(request, context));

        verify(context, times(3))
                .buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void shouldValidateUpiSuccessfully() {

        PaymentRequest request = baseRequest();

        request.setPaymentMethod(PaymentMethod.UPI);
        request.setUpiId("abc@ybl");

        assertTrue(
                validator.isValid(request, context));
    }

    @Test
    void shouldFailUpiValidation() {

        PaymentRequest request = baseRequest();

        request.setPaymentMethod(PaymentMethod.UPI);

        assertFalse(
                validator.isValid(request, context));
    }

    @Test
    void shouldValidatePaypalSuccessfully() {

        PaymentRequest request = baseRequest();

        request.setPaymentMethod(PaymentMethod.PAYPAL);
        request.setPaypalEmail("abc@test.com");

        assertTrue(
                validator.isValid(request, context));
    }

    @Test
    void shouldFailPaypalValidation() {

        PaymentRequest request = baseRequest();

        request.setPaymentMethod(PaymentMethod.PAYPAL);

        assertFalse(
                validator.isValid(request, context));
    }

}