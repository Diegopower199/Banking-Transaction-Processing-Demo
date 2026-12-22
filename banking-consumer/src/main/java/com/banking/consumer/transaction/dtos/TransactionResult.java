package com.banking.consumer.transaction.dtos;

import java.math.BigDecimal;

import com.banking.consumer.transaction.enums.TransactionStatus;

public record TransactionResult(
        String transactionId,
        Long accountId,
        BigDecimal amount,
        String type,
        TransactionStatus status,
        String reason) {
}
