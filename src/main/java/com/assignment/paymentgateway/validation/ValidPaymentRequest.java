package com.assignment.paymentgateway.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = PaymentRequestValidator.class)
public @interface ValidPaymentRequest {

    String message() default "Invalid Payment Request";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}