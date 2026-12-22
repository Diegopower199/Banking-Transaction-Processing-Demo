package com.banking.consumer.transaction.dtos;

import java.math.BigDecimal;

public record TransactionRequest(
        String transactionId,
        Long accountId,
        BigDecimal amount,
        String type) {
}
