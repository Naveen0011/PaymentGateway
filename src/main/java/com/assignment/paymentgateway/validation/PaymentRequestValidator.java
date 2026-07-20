package com.assignment.paymentgateway.validation;

import com.assignment.paymentgateway.dto.PaymentRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PaymentRequestValidator
        implements ConstraintValidator<ValidPaymentRequest, PaymentRequest> {

    @Override
    public boolean isValid(
            PaymentRequest request,
            ConstraintValidatorContext context) {

        if (request == null) {
            return true;
        }

        if (request.getPaymentMethod() == null) {
            return true;
        }

        context.disableDefaultConstraintViolation();

        return switch (request.getPaymentMethod()) {

            case CARD -> validateCard(request, context);

            case UPI -> validateUpi(request, context);

            case PAYPAL -> validatePaypal(request, context);

            default -> true;
        };
    }

    private boolean validateCard(
            PaymentRequest request,
            ConstraintValidatorContext context) {

        boolean valid = true;

        if (!StringUtils.hasText(request.getCardNumber())) {

            addViolation(
                    context,
                    "cardNumber",
                    "Card Number is mandatory.");

            valid = false;
        }

        if (!StringUtils.hasText(request.getExpiryDate())) {

            addViolation(
                    context,
                    "expiryDate",
                    "Expiry Date is mandatory.");

            valid = false;
        }

        if (!StringUtils.hasText(request.getCvv())) {

            addViolation(
                    context,
                    "cvv",
                    "CVV is mandatory.");

            valid = false;
        }

        return valid;
    }

    private boolean validateUpi(
            PaymentRequest request,
            ConstraintValidatorContext context) {

        if (!StringUtils.hasText(request.getUpiId())) {

            addViolation(
                    context,
                    "upiId",
                    "UPI Id is mandatory.");

            return false;
        }

        return true;
    }

    private boolean validatePaypal(
            PaymentRequest request,
            ConstraintValidatorContext context) {

        if (!StringUtils.hasText(request.getPaypalEmail())) {

            addViolation(
                    context,
                    "paypalEmail",
                    "Paypal Email is mandatory.");

            return false;
        }

        return true;
    }

    private void addViolation(
            ConstraintValidatorContext context,
            String field,
            String message) {

        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}