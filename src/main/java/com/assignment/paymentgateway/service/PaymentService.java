package com.assignment.paymentgateway.service;

import com.assignment.paymentgateway.dto.PaymentRequest;
import com.assignment.paymentgateway.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {

    /**
     * Processes a payment request.
     *
     * @param request payment request
     * @return payment response
     */
    PaymentResponse processPayment(PaymentRequest request);

    /**
     * Retrieves a transaction by transaction id.
     *
     * @param transactionId business transaction id
     * @return payment response
     */
    PaymentResponse getTransaction(String transactionId);

    /**
     * Retrieves all transactions.
     *
     * @return list of transactions
     */
    List<PaymentResponse> getAllTransactions();

    /**
     * Cancels a payment.
     *
     * @param transactionId transaction id
     */
    void cancelPayment(String transactionId);

}