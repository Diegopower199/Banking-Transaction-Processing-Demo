package com.banking.consumer.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.banking.consumer.enums.TransactionStatus;

public record TransactionResult(
        UUID transactionId,
        Long accountId,
        BigDecimal amount,
        String type,
        TransactionStatus status,
        String reason) {
}