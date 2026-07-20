package com.assignment.paymentgateway.util;

import java.util.UUID;

/**
 * Utility class for generating unique business transaction IDs.
 */
public final class TransactionIdGenerator {

    private TransactionIdGenerator() {
        // Prevent instantiation
    }

    public static String generate() {
        return "TXN-" +
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 16)
                        .toUpperCase();
    }
}