package com.banking.producer.transaction.dtos;

import java.math.BigDecimal;

public record TransactionRequest(
        String transactionId,
        Long accountId,
        BigDecimal amount,
        String type) {
}
