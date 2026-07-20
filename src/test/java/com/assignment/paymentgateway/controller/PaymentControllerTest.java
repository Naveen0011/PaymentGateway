package com.assignment.paymentgateway.controller;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.dto.PaymentResponse;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.enums.PaymentStatus;
import com.assignment.paymentgateway.exception.GlobalExceptionHandler;
import com.assignment.paymentgateway.exception.TransactionNotFoundException;
import com.assignment.paymentgateway.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@Import(GlobalExceptionHandler.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    private PaymentRequest buildRequest() {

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

    private PaymentResponse buildResponse() {

        return PaymentResponse.builder()
                .transactionId("TXN100001")
                .amount(BigDecimal.valueOf(1000))
                .currency(Currency.INR)
                .paymentMethod(PaymentMethod.CARD)
                .providerReference("AUTH123")
                .status(PaymentStatus.SUCCESS)
                .message("Payment Successful")
                .build();
    }

    @Nested
    @DisplayName("Process Payment")
    class ProcessPayment {

        @Test
        @DisplayName("Should process payment successfully")
        void shouldProcessPaymentSuccessfully() throws Exception {

            PaymentRequest request = buildRequest();

            PaymentResponse response = buildResponse();

            when(paymentService.processPayment(any()))
                    .thenReturn(response);

            mockMvc.perform(post("/api/v1/payments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.transactionId")
                            .value("TXN100001"))
                    .andExpect(jsonPath("$.data.status")
                            .value("SUCCESS"))
                    .andExpect(jsonPath("$.data.providerReference")
                            .value("AUTH123"));
        }

        @Test
        @DisplayName("Should return validation error")
        void shouldReturnValidationError() throws Exception {

            PaymentRequest request = new PaymentRequest();

            mockMvc.perform(post("/api/v1/payments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }

    }

    @Nested
    @DisplayName("Get Payment Tests")
    class GetPaymentTests {

        @Test
        @DisplayName("Should return payment by transaction id")
        void shouldReturnPayment() throws Exception {

            PaymentResponse response = buildResponse();

            when(paymentService.getTransaction("TXN100001"))
                    .thenReturn(response);

            mockMvc.perform(
                            get("/api/v1/payments/TXN100001")
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.transactionId")
                            .value("TXN100001"))
                    .andExpect(jsonPath("$.data.status")
                            .value("SUCCESS"));
        }

        @Test
        @DisplayName("Should return 404 when transaction not found")
        void shouldReturnNotFound() throws Exception {

            when(paymentService.getTransaction("INVALID"))
                    .thenThrow(
                            new TransactionNotFoundException("INVALID"));

            mockMvc.perform(
                            get("/api/v1/payments/INVALID")
                    )
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code")
                            .value("TRANSACTION_NOT_FOUND"))
                    .andExpect(jsonPath("$.error.message")
                            .value("Transaction not found : INVALID"));
        }

    }

    @Nested
    @DisplayName("Get All Payments Tests")
    class GetAllPaymentsTests {

        @Test
        @DisplayName("Should return all payments")
        void shouldReturnAllPayments() throws Exception {

            when(paymentService.getAllTransactions())
                    .thenReturn(List.of(buildResponse()));

            mockMvc.perform(
                            get("/api/v1/payments")
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.length()").value(1))
                    .andExpect(jsonPath("$.data[0].transactionId")
                            .value("TXN100001"));
        }

    }

    @Nested
    @DisplayName("Cancel Payment Tests")
    class CancelPaymentTests {

        @Test
        @DisplayName("Should cancel payment successfully")
        void shouldCancelPayment() throws Exception {

            doNothing()
                    .when(paymentService)
                    .cancelPayment("TXN100001");

            mockMvc.perform(
                            post("/api/v1/payments/TXN100001/cancel")
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data")
                            .value("Payment cancelled successfully."));
        }

        @Test
        @DisplayName("Should return 404 while cancelling invalid transaction")
        void shouldReturn404WhileCancelling() throws Exception {

            doThrow(new TransactionNotFoundException("INVALID"))
                    .when(paymentService)
                    .cancelPayment("INVALID");

            mockMvc.perform(
                            post("/api/v1/payments/INVALID/cancel")
                    )
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code")
                            .value("TRANSACTION_NOT_FOUND"))
                    .andExpect(jsonPath("$.error.message")
                            .value("Transaction not found : INVALID"));
        }

    }

    @Nested
    @DisplayName("Unhandled Exception Tests")
    class ExceptionTests {

        @Test
        @DisplayName("Should return internal server error")
        void shouldReturnInternalServerError() throws Exception {

            when(paymentService.getTransaction("TXN100001"))
                    .thenThrow(new RuntimeException("Unexpected Error"));

            mockMvc.perform(
                            get("/api/v1/payments/TXN100001")
                    )
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code")
                            .value("INTERNAL_SERVER_ERROR"))
                    .andExpect(jsonPath("$.error.message")
                            .value("Something went wrong. Please contact support."));
        }

    }
}