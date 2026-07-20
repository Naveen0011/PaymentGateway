package com.assignment.paymentgateway.exception;

import com.assignment.paymentgateway.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    private HttpServletRequest request;

    @BeforeEach
    void setUp() {

        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);
    }

    @Test
    void shouldHandleTransactionNotFoundException() {

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleTransactionNotFound(
                        new TransactionNotFoundException("TXN1"),
                        request);

        assertEquals(404, response.getStatusCode().value());
        assertFalse(response.getBody().isSuccess());
        assertEquals(
                "TRANSACTION_NOT_FOUND",
                response.getBody().getError().getCode());
    }

    @Test
    void shouldHandleCurrencyConversionException() {

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleCurrencyConversion(
                        new CurrencyConversionException("Conversion failed"),
                        request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "CURRENCY_CONVERSION_ERROR",
                response.getBody().getError().getCode());
    }

    @Test
    void shouldHandlePaymentValidationException() {

        ResponseEntity<ApiResponse<Void>> response =
                handler.handlePaymentValidation(
                        new PaymentValidationException("Invalid Payment"),
                        request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "PAYMENT_VALIDATION_ERROR",
                response.getBody().getError().getCode());
    }

    @Test
    void shouldHandleIllegalArgumentException() {

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleIllegalArgument(
                        new IllegalArgumentException("Bad Request"),
                        request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "BAD_REQUEST",
                response.getBody().getError().getCode());
    }

    @Test
    void shouldHandleConstraintViolationException() {

        ConstraintViolationException exception =
                new ConstraintViolationException(
                        "Constraint Failed",
                        Set.of());

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleConstraintViolation(
                        exception,
                        request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "CONSTRAINT_VIOLATION",
                response.getBody().getError().getCode());
    }

    @Test
    void shouldHandleUnexpectedException() {

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleException(
                        new RuntimeException("Boom"),
                        request);

        assertEquals(500, response.getStatusCode().value());
        assertEquals(
                "INTERNAL_SERVER_ERROR",
                response.getBody().getError().getCode());
    }

    @Test
    void shouldHandleMethodArgumentNotValidException() {

        Dummy dummy = new Dummy();

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(dummy, "dummy");

        bindingResult.addError(
                new FieldError(
                        "dummy",
                        "name",
                        "Name is mandatory"));

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        null,
                        bindingResult);

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleMethodArgumentNotValid(
                        exception,
                        request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "VALIDATION_ERROR",
                response.getBody().getError().getCode());

        assertNotNull(
                response.getBody()
                        .getError()
                        .getValidationErrors());

        assertEquals(
                "Name is mandatory",
                response.getBody()
                        .getError()
                        .getValidationErrors()
                        .get("name"));
    }

    private static class Dummy {
        private String name;
    }
}