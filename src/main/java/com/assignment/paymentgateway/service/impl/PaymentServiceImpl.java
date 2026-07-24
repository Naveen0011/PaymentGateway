package com.assignment.paymentgateway.service.impl;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.dto.PaymentResponse;
import com.assignment.paymentgateway.entity.PaymentTransaction;
import com.assignment.paymentgateway.enums.Currency;
import com.assignment.paymentgateway.enums.PaymentMethod;
import com.assignment.paymentgateway.enums.PaymentStatus;
import com.assignment.paymentgateway.event.PaymentCompletedEvent;
import com.assignment.paymentgateway.exception.TransactionNotFoundException;
import com.assignment.paymentgateway.factory.PaymentProcessorFactory;
import com.assignment.paymentgateway.integration.payment.PaymentProviderResponse;
import com.assignment.paymentgateway.mapper.PaymentMapper;
import com.assignment.paymentgateway.monitoring.PaymentMetrics;
import com.assignment.paymentgateway.repository.PaymentTransactionRepository;
import com.assignment.paymentgateway.service.CurrencyService;
import com.assignment.paymentgateway.service.PaymentService;
import com.assignment.paymentgateway.service.TokenizationService;
import com.assignment.paymentgateway.service.provider.PaymentProvider;
import com.assignment.paymentgateway.util.TransactionIdGenerator;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository repository;
    private final PaymentProcessorFactory processorFactory;
    private final CurrencyService currencyService;
    private final TokenizationService tokenizationService;
    private final PaymentMapper paymentMapper;
    private final PaymentMetrics paymentMetrics;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {

        paymentMetrics.recordPaymentReceived();

        Timer.Sample sample = paymentMetrics.startPaymentTimer();

        try {

            log.info(
                    "Initiating payment | Customer={} | Method={} | Amount={} {}",
                    request.getCustomerEmail(),
                    request.getPaymentMethod(),
                    request.getAmount(),
                    request.getCurrency());

            String transactionId = TransactionIdGenerator.generate();

            log.debug("Generated Transaction Id={}", transactionId);

            String cardToken = generateCardToken(request);

            BigDecimal convertedAmount = currencyService.convert(
                    request.getAmount(),
                    request.getCurrency(),
                    Currency.INR);

            log.info(
                    "Currency conversion completed | Original={} {} | Converted={} {}",
                    request.getAmount(),
                    request.getCurrency(),
                    convertedAmount,
                    Currency.INR);

            PaymentProvider provider =
                    processorFactory.getProcessor(request.getPaymentMethod());

            paymentMetrics.recordProviderCall(request.getPaymentMethod());

            log.info(
                    "Delegating request to payment provider | Method={}",
                    request.getPaymentMethod());

            PaymentProviderResponse providerResponse =
                    provider.process(request);

            log.info(
                    "Payment provider responded | Success={} | ProviderReference={}",
                    providerResponse.isSuccessful(),
                    providerResponse.getProviderReference());

            if (providerResponse.isSuccessful()) {
                paymentMetrics.recordPaymentSuccess();
            } else {
                paymentMetrics.recordPaymentFailure();
            }

            PaymentTransaction transaction = buildTransaction(
                    request,
                    transactionId,
                    cardToken,
                    convertedAmount,
                    providerResponse);

            PaymentTransaction savedTransaction = repository.save(transaction);

            eventPublisher.publishEvent(
                    new PaymentCompletedEvent(this, savedTransaction));

            log.info(
                    "PaymentCompletedEvent published | TransactionId={}",
                    savedTransaction.getTransactionId());

            log.info(
                    "Transaction persisted successfully | TransactionId={} | Status={}",
                    savedTransaction.getTransactionId(),
                    savedTransaction.getStatus());

            PaymentResponse response = paymentMapper.toResponse(savedTransaction);

            log.info(
                    "Payment completed successfully | TransactionId={}",
                    savedTransaction.getTransactionId());

            return response;

        } catch (Exception ex) {

            paymentMetrics.recordPaymentFailure();

            log.error("Payment processing failed.", ex);

            throw ex;

        } finally {

            paymentMetrics.stopPaymentTimer(sample);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getTransaction(String transactionId) {

        log.info("Fetching transaction | TransactionId={}", transactionId);

        PaymentTransaction transaction = repository
                .findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(transactionId));

        log.info(
                "Transaction found | TransactionId={} | Status={}",
                transaction.getTransactionId(),
                transaction.getStatus());

        return paymentMapper.toResponse(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllTransactions() {

        log.info("Fetching all payment transactions.");

        List<PaymentResponse> responses = repository.findAll()
                .stream()
                .map(paymentMapper::toResponse)
                .toList();

        log.info("Retrieved {} payment transaction(s).", responses.size());

        return responses;
    }

    @Override
    public void cancelPayment(String transactionId) {

        log.info("Cancelling payment | TransactionId={}", transactionId);

        PaymentTransaction transaction = repository
                .findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(transactionId));

        transaction.setStatus(PaymentStatus.CANCELLED);
        transaction.setStatusMessage("Payment cancelled");

        repository.save(transaction);

        log.info(
                "Payment cancelled successfully | TransactionId={}",
                transactionId);
    }

    /**
     * Generates token only for card payments.
     */
    private String generateCardToken(PaymentRequest request) {

        if (request.getPaymentMethod() != PaymentMethod.CARD) {
            return null;
        }

        log.debug("Generating card token.");

        String token = tokenizationService.tokenize(request.getCardNumber());

        log.debug("Card token generated successfully.");

        return token;
    }

    /**
     * Creates payment transaction entity.
     */
    private PaymentTransaction buildTransaction(
            PaymentRequest request,
            String transactionId,
            String cardToken,
            BigDecimal convertedAmount,
            PaymentProviderResponse providerResponse) {

        return PaymentTransaction.builder()
                .transactionId(transactionId)
                .amount(convertedAmount)
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .cardToken(cardToken)
                .providerReference(providerResponse.getProviderReference())
                .bankReference(providerResponse.getBankReference())
                .status(providerResponse.isSuccessful()
                        ? PaymentStatus.SUCCESS
                        : PaymentStatus.FAILED)
                .statusMessage(providerResponse.getMessage())
                .build();
    }

}