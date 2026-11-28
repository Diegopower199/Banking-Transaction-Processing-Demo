package com.banking.consumer.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionRequest(
        UUID transactionId,
        Long accountId,
        BigDecimal amount,
        String type) {
}