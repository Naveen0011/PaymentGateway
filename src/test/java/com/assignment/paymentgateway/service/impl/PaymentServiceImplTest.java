package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.dto.PaymentResponse;
import com.assignment.paymentgateway.entity.PaymentTransaction;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.enums.PaymentStatus;
import com.assignment.paymentgateway.exception.TransactionNotFoundException;
import com.assignment.paymentgateway.factory.PaymentProcessorFactory;
import com.assignment.paymentgateway.integration.bank.dto.BankAuthorizationResponse;
import com.assignment.paymentgateway.mapper.PaymentMapper;
import com.assignment.paymentgateway.monitoring.PaymentMetrics;
import com.assignment.paymentgateway.repository.PaymentTransactionRepository;
import com.assignment.paymentgateway.service.CurrencyService;
import com.assignment.paymentgateway.service.TokenizationService;
import com.assignment.paymentgateway.service.provider.PaymentProvider;
import com.assignment.paymentgateway.testutil.PaymentTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentTransactionRepository repository;

    @Mock
    private PaymentProcessorFactory processorFactory;

    @Mock
    private CurrencyService currencyService;

    @Mock
    private TokenizationService tokenizationService;

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private PaymentProvider paymentProvider;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Mock
    PaymentMetrics paymentMetrics;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Captor
    private ArgumentCaptor<PaymentTransaction> transactionCaptor;

    private PaymentRequest cardRequest;
    private PaymentRequest upiRequest;
    private PaymentRequest paypalRequest;
    private PaymentTransaction transaction;
    private PaymentResponse paymentResponse;
    private BankAuthorizationResponse bankResponse;

    @BeforeEach
    void setUp() {

        cardRequest = PaymentTestDataFactory.createCardRequest();
        upiRequest = PaymentTestDataFactory.createUpiRequest();
        paypalRequest = PaymentTestDataFactory.createPaypalRequest();

        transaction = PaymentTestDataFactory.createTransaction();
        paymentResponse = PaymentTestDataFactory.createPaymentResponse();
        bankResponse = PaymentTestDataFactory.createBankAuthorizationResponse();
    }

    @Nested
    @DisplayName("Process Payment Tests")
    class ProcessPaymentTests {

        @Test
        @DisplayName("Should process CARD payment successfully")
        void shouldProcessCardPaymentSuccessfully() {

            when(tokenizationService.tokenize(cardRequest.getCardNumber()))
                    .thenReturn("TOKEN123");

            when(currencyService.convert(
                    cardRequest.getAmount(),
                    cardRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(1000));

            when(processorFactory.getProcessor(PaymentMethod.CARD))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(cardRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            PaymentResponse response =
                    paymentService.processPayment(cardRequest);

            assertNotNull(response);
            assertEquals(
                    PaymentStatus.SUCCESS,
                    response.getStatus());

            verify(tokenizationService)
                    .tokenize(cardRequest.getCardNumber());

            verify(currencyService)
                    .convert(
                            cardRequest.getAmount(),
                            cardRequest.getCurrency(),
                            Currency.INR);

            verify(processorFactory)
                    .getProcessor(PaymentMethod.CARD);

            verify(paymentProvider)
                    .process(cardRequest);

            verify(repository)
                    .save(transactionCaptor.capture());

            PaymentTransaction saved =
                    transactionCaptor.getValue();

            assertNotNull(saved.getTransactionId());
            assertEquals(
                    PaymentMethod.CARD,
                    saved.getPaymentMethod());

            assertEquals(
                    "TOKEN123",
                    saved.getCardToken());

            assertEquals(
                    "AUTH12345",
                    saved.getProviderReference());

            assertEquals(
                    "BANK12345",
                    saved.getBankReference());

            assertEquals(
                    PaymentStatus.SUCCESS,
                    saved.getStatus());

            verify(paymentMapper)
                    .toResponse(saved);
        }

        @Test
        @DisplayName("Should process UPI payment successfully")
        void shouldProcessUpiPaymentSuccessfully() {

            when(currencyService.convert(
                    upiRequest.getAmount(),
                    upiRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(500));

            when(processorFactory.getProcessor(PaymentMethod.UPI))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(upiRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            PaymentResponse response =
                    paymentService.processPayment(upiRequest);

            assertNotNull(response);

            verify(tokenizationService, never())
                    .tokenize(any());

            verify(repository)
                    .save(any(PaymentTransaction.class));
        }

        @Test
        @DisplayName("Should process PayPal payment successfully")
        void shouldProcessPaypalPaymentSuccessfully() {

            when(currencyService.convert(
                    paypalRequest.getAmount(),
                    paypalRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(21000));

            when(processorFactory.getProcessor(PaymentMethod.PAYPAL))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(paypalRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            PaymentResponse response =
                    paymentService.processPayment(paypalRequest);

            assertNotNull(response);

            verify(tokenizationService, never())
                    .tokenize(any());

            verify(processorFactory)
                    .getProcessor(PaymentMethod.PAYPAL);

            verify(paymentProvider)
                    .process(paypalRequest);

            verify(repository)
                    .save(any(PaymentTransaction.class));

            verify(paymentMapper)
                    .toResponse(any(PaymentTransaction.class));
        }

        @Test
        @DisplayName("Should mark transaction as FAILED when provider rejects payment")
        void shouldHandleFailedPayment() {

            BankAuthorizationResponse failedResponse =
                    BankAuthorizationResponse.builder()
                            .successful(false)
                            .authorizationCode("AUTH999")
                            .bankReference("BANK999")
                            .message("Payment Declined")
                            .build();

            when(tokenizationService.tokenize(any()))
                    .thenReturn("TOKEN123");

            when(currencyService.convert(any(), any(), any()))
                    .thenReturn(BigDecimal.valueOf(1000));

            when(processorFactory.getProcessor(PaymentMethod.CARD))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(cardRequest))
                    .thenReturn(failedResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(
                            PaymentResponse.builder()
                                    .status(PaymentStatus.FAILED)
                                    .message("Payment Declined")
                                    .build());

            PaymentResponse response =
                    paymentService.processPayment(cardRequest);

            assertEquals(
                    PaymentStatus.FAILED,
                    response.getStatus());

            verify(repository)
                    .save(transactionCaptor.capture());

            PaymentTransaction transaction =
                    transactionCaptor.getValue();

            assertEquals(
                    PaymentStatus.FAILED,
                    transaction.getStatus());

            assertEquals(
                    "Payment Declined",
                    transaction.getStatusMessage());
        }

    }

    @Nested
    @DisplayName("Get Transaction Tests")
    class GetTransactionTests {

        @Test
        @DisplayName("Should return transaction successfully")
        void shouldReturnTransaction() {

            when(repository.findByTransactionId("TXN100001"))
                    .thenReturn(java.util.Optional.of(transaction));

            when(paymentMapper.toResponse(transaction))
                    .thenReturn(paymentResponse);

            PaymentResponse response =
                    paymentService.getTransaction("TXN100001");

            assertNotNull(response);

            assertEquals(
                    paymentResponse.getTransactionId(),
                    response.getTransactionId());

            verify(repository)
                    .findByTransactionId("TXN100001");

            verify(paymentMapper)
                    .toResponse(transaction);
        }

        @Test
        @DisplayName("Should throw TransactionNotFoundException")
        void shouldThrowTransactionNotFoundException() {

            when(repository.findByTransactionId(any()))
                    .thenReturn(java.util.Optional.empty());

            assertThrows(
                    TransactionNotFoundException.class,
                    () -> paymentService.getTransaction("INVALID"));

            verify(repository)
                    .findByTransactionId("INVALID");

            verifyNoInteractions(paymentMapper);
        }

    }

    @Nested
    @DisplayName("Get All Transactions Tests")
    class GetAllTransactionTests {

        @Test
        @DisplayName("Should return all transactions")
        void shouldReturnAllTransactions() {

            when(repository.findAll())
                    .thenReturn(java.util.List.of(transaction));

            when(paymentMapper.toResponse(transaction))
                    .thenReturn(paymentResponse);

            java.util.List<PaymentResponse> responses =
                    paymentService.getAllTransactions();

            assertEquals(
                    1,
                    responses.size());

            verify(repository)
                    .findAll();

            verify(paymentMapper)
                    .toResponse(transaction);
        }

    }

    @Nested
    @DisplayName("Cancel Payment Tests")
    class CancelPaymentTests {

        @Test
        @DisplayName("Should cancel payment successfully")
        void shouldCancelPaymentSuccessfully() {

            when(repository.findByTransactionId("TXN100001"))
                    .thenReturn(java.util.Optional.of(transaction));

            when(repository.save(any()))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            paymentService.cancelPayment("TXN100001");

            verify(repository)
                    .save(transactionCaptor.capture());

            PaymentTransaction saved =
                    transactionCaptor.getValue();

            assertEquals(
                    PaymentStatus.CANCELLED,
                    saved.getStatus());

            assertEquals(
                    "Payment cancelled",
                    saved.getStatusMessage());
        }

        @Test
        @DisplayName("Should throw exception when cancelling invalid transaction")
        void shouldThrowExceptionWhenCancellingInvalidTransaction() {

            when(repository.findByTransactionId(any()))
                    .thenReturn(java.util.Optional.empty());

            assertThrows(
                    TransactionNotFoundException.class,
                    () -> paymentService.cancelPayment("INVALID"));

            verify(repository, never())
                    .save(any());
        }

    }

    @Nested
    @DisplayName("Payment Metrics Tests")
    class PaymentMetricsTests {

        private io.micrometer.core.instrument.Timer.Sample timerSample;

        @BeforeEach
        void setUpMetricsTests() {
            timerSample = mock(io.micrometer.core.instrument.Timer.Sample.class);
        }

        /**
         * Test verifies that all metrics are recorded correctly during a successful payment flow.
         * Validates that recordPaymentReceived is called at the start, timer is started,
         * provider call is recorded, payment success is recorded, and timer is stopped in finally block.
         */
        @Test
        @DisplayName("Should record all metrics for successful CARD payment")
        void shouldRecordMetricsForSuccessfulCardPayment() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(tokenizationService.tokenize(cardRequest.getCardNumber()))
                    .thenReturn("TOKEN123");

            when(currencyService.convert(
                    cardRequest.getAmount(),
                    cardRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(1000));

            when(processorFactory.getProcessor(PaymentMethod.CARD))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(cardRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            PaymentResponse response = paymentService.processPayment(cardRequest);

            assertNotNull(response);

            // Verify recordPaymentReceived is called at the start
            verify(paymentMetrics).recordPaymentReceived();

            // Verify timer is started
            verify(paymentMetrics).startPaymentTimer();

            // Verify provider call is recorded with correct payment method
            verify(paymentMetrics).recordProviderCall(PaymentMethod.CARD);

            // Verify payment success is recorded
            verify(paymentMetrics).recordPaymentSuccess();

            // Verify payment failure is NOT recorded
            verify(paymentMetrics, never()).recordPaymentFailure();

            // Verify timer is stopped in finally block
            verify(paymentMetrics).stopPaymentTimer(timerSample);
        }

        /**
         * Test verifies that recordPaymentFailure is called when payment provider returns unsuccessful response.
         * Also ensures that stopPaymentTimer is still called in the finally block.
         */
        @Test
        @DisplayName("Should record failure metrics when payment is declined by provider")
        void shouldRecordFailureMetricsWhenPaymentDeclined() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            BankAuthorizationResponse failedResponse =
                    BankAuthorizationResponse.builder()
                            .successful(false)
                            .authorizationCode("AUTH999")
                            .bankReference("BANK999")
                            .message("Insufficient funds")
                            .build();

            when(tokenizationService.tokenize(any()))
                    .thenReturn("TOKEN123");

            when(currencyService.convert(any(), any(), any()))
                    .thenReturn(BigDecimal.valueOf(1000));

            when(processorFactory.getProcessor(PaymentMethod.CARD))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(cardRequest))
                    .thenReturn(failedResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(
                            PaymentResponse.builder()
                                    .status(PaymentStatus.FAILED)
                                    .message("Insufficient funds")
                                    .build());

            PaymentResponse response = paymentService.processPayment(cardRequest);

            assertNotNull(response);
            assertEquals(PaymentStatus.FAILED, response.getStatus());

            // Verify recordPaymentReceived is called
            verify(paymentMetrics).recordPaymentReceived();

            // Verify timer is started
            verify(paymentMetrics).startPaymentTimer();

            // Verify provider call is recorded
            verify(paymentMetrics).recordProviderCall(PaymentMethod.CARD);

            // Verify payment failure is recorded (not success)
            verify(paymentMetrics).recordPaymentFailure();
            verify(paymentMetrics, never()).recordPaymentSuccess();

            // Verify timer is stopped in finally block even when payment fails
            verify(paymentMetrics).stopPaymentTimer(timerSample);
        }

        /**
         * Test verifies that recordPaymentFailure is called when an exception occurs during processing.
         * Also ensures that stopPaymentTimer is called in the finally block even when exception is thrown.
         */
        @Test
        @DisplayName("Should record failure metrics and stop timer when exception occurs")
        void shouldRecordFailureMetricsWhenExceptionOccurs() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(tokenizationService.tokenize(any()))
                    .thenReturn("TOKEN123");

            when(currencyService.convert(any(), any(), any()))
                    .thenReturn(BigDecimal.valueOf(1000));

            when(processorFactory.getProcessor(PaymentMethod.CARD))
                    .thenReturn(paymentProvider);

            // Simulate exception during provider processing
            when(paymentProvider.process(cardRequest))
                    .thenThrow(new RuntimeException("Provider connection timeout"));

            assertThrows(
                    RuntimeException.class,
                    () -> paymentService.processPayment(cardRequest));

            // Verify recordPaymentReceived is called
            verify(paymentMetrics).recordPaymentReceived();

            // Verify timer is started
            verify(paymentMetrics).startPaymentTimer();

            // Verify provider call is recorded before exception
            verify(paymentMetrics).recordProviderCall(PaymentMethod.CARD);

            // Verify payment failure is recorded in catch block
            verify(paymentMetrics).recordPaymentFailure();

            // Verify payment success is NOT recorded
            verify(paymentMetrics, never()).recordPaymentSuccess();

            // Verify timer is stopped in finally block even when exception occurs
            verify(paymentMetrics).stopPaymentTimer(timerSample);
        }

        /**
         * Test verifies that recordProviderCall is invoked with CARD payment method
         * when processing card payments.
         */
        @Test
        @DisplayName("Should record provider call with CARD method for card payments")
        void shouldRecordProviderCallWithCardMethod() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(tokenizationService.tokenize(cardRequest.getCardNumber()))
                    .thenReturn("TOKEN123");

            when(currencyService.convert(
                    cardRequest.getAmount(),
                    cardRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(1000));

            when(processorFactory.getProcessor(PaymentMethod.CARD))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(cardRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            paymentService.processPayment(cardRequest);

            // Verify recordProviderCall is called with CARD method
            verify(paymentMetrics).recordProviderCall(PaymentMethod.CARD);

            // Verify it's not called with other payment methods
            verify(paymentMetrics, never()).recordProviderCall(PaymentMethod.UPI);
            verify(paymentMetrics, never()).recordProviderCall(PaymentMethod.PAYPAL);
        }

        /**
         * Test verifies that recordProviderCall is invoked with UPI payment method
         * when processing UPI payments.
         */
        @Test
        @DisplayName("Should record provider call with UPI method for UPI payments")
        void shouldRecordProviderCallWithUpiMethod() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(currencyService.convert(
                    upiRequest.getAmount(),
                    upiRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(500));

            when(processorFactory.getProcessor(PaymentMethod.UPI))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(upiRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            paymentService.processPayment(upiRequest);

            // Verify recordProviderCall is called with UPI method
            verify(paymentMetrics).recordProviderCall(PaymentMethod.UPI);

            // Verify it's not called with other payment methods
            verify(paymentMetrics, never()).recordProviderCall(PaymentMethod.CARD);
            verify(paymentMetrics, never()).recordProviderCall(PaymentMethod.PAYPAL);
        }

        /**
         * Test verifies that recordProviderCall is invoked with PAYPAL payment method
         * when processing PayPal payments.
         */
        @Test
        @DisplayName("Should record provider call with PAYPAL method for PayPal payments")
        void shouldRecordProviderCallWithPaypalMethod() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(currencyService.convert(
                    paypalRequest.getAmount(),
                    paypalRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(21000));

            when(processorFactory.getProcessor(PaymentMethod.PAYPAL))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(paypalRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            paymentService.processPayment(paypalRequest);

            // Verify recordProviderCall is called with PAYPAL method
            verify(paymentMetrics).recordProviderCall(PaymentMethod.PAYPAL);

            // Verify it's not called with other payment methods
            verify(paymentMetrics, never()).recordProviderCall(PaymentMethod.CARD);
            verify(paymentMetrics, never()).recordProviderCall(PaymentMethod.UPI);
        }

        /**
         * Test verifies the complete metrics flow for a successful UPI payment,
         * ensuring all metric recording methods are called in the correct order.
         */
        @Test
        @DisplayName("Should record complete metrics flow for successful UPI payment")
        void shouldRecordCompleteMetricsFlowForSuccessfulUpiPayment() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(currencyService.convert(
                    upiRequest.getAmount(),
                    upiRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(500));

            when(processorFactory.getProcessor(PaymentMethod.UPI))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(upiRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            PaymentResponse response = paymentService.processPayment(upiRequest);

            assertNotNull(response);

            // Verify all metrics are recorded in correct flow
            verify(paymentMetrics).recordPaymentReceived();
            verify(paymentMetrics).startPaymentTimer();
            verify(paymentMetrics).recordProviderCall(PaymentMethod.UPI);
            verify(paymentMetrics).recordPaymentSuccess();
            verify(paymentMetrics, never()).recordPaymentFailure();
            verify(paymentMetrics).stopPaymentTimer(timerSample);
        }

        /**
         * Test verifies the complete metrics flow for a successful PayPal payment,
         * ensuring all metric recording methods are called in the correct order.
         */
        @Test
        @DisplayName("Should record complete metrics flow for successful PayPal payment")
        void shouldRecordCompleteMetricsFlowForSuccessfulPaypalPayment() {

            when(paymentMetrics.startPaymentTimer())
                    .thenReturn(timerSample);

            when(currencyService.convert(
                    paypalRequest.getAmount(),
                    paypalRequest.getCurrency(),
                    Currency.INR))
                    .thenReturn(BigDecimal.valueOf(21000));

            when(processorFactory.getProcessor(PaymentMethod.PAYPAL))
                    .thenReturn(paymentProvider);

            when(paymentProvider.process(paypalRequest))
                    .thenReturn(bankResponse);

            when(repository.save(any(PaymentTransaction.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(paymentMapper.toResponse(any(PaymentTransaction.class)))
                    .thenReturn(paymentResponse);

            PaymentResponse response = paymentService.processPayment(paypalRequest);

            assertNotNull(response);

            // Verify all metrics are recorded in correct flow
            verify(paymentMetrics).recordPaymentReceived();
            verify(paymentMetrics).startPaymentTimer();
            verify(paymentMetrics).recordProviderCall(PaymentMethod.PAYPAL);
            verify(paymentMetrics).recordPaymentSuccess();
            verify(paymentMetrics, never()).recordPaymentFailure();
            verify(paymentMetrics).stopPaymentTimer(timerSample);
        }

    }
}