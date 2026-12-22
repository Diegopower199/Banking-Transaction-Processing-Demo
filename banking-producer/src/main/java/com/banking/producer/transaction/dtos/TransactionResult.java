package com.banking.producer.transaction.dtos;

import java.math.BigDecimal;

public record TransactionResult(
        String transactionId,
        Long accountId,
        BigDecimal amount,
        String type,
        String status,
        String reason) {
}
