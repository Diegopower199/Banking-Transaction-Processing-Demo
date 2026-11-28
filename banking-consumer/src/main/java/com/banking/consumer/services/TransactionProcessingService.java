package com.banking.consumer.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.banking.consumer.dto.TransactionRequest;
import com.banking.consumer.dto.TransactionResult;
import com.banking.consumer.enums.TransactionStatus;
import com.banking.consumer.enums.TransactionType;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionProcessingService {

    public TransactionResult processTransaction(TransactionRequest transactionRequest) {

        // Validate account ID.
        if (transactionRequest.accountId() == null || transactionRequest.accountId() <= 0) {
            log.warn("Transaction rejected: Invalid account ID. Transaction: {}", transactionRequest);
            return createResult(transactionRequest, TransactionStatus.REJECTED, "Invalid account ID");
        }

        // Validate transaction amount.
        if (transactionRequest.amount() == null ||
                transactionRequest.amount().compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Transaction rejected: Invalid amount. Transaction: {}", transactionRequest);
            return createResult(transactionRequest, TransactionStatus.REJECTED, "Invalid amount");
        }

        // Validate transaction type.
        if (!TransactionType.TRANSFER.name().equals(transactionRequest.type())) {
            log.warn("Transaction rejected: Invalid transaction type. Transaction: {}", transactionRequest);
            return createResult(transactionRequest, TransactionStatus.REJECTED, "Invalid transaction type");
        }

        log.info("Transaction approved: {}", transactionRequest);

        return createResult(transactionRequest, TransactionStatus.APPROVED, null);
    }

    private TransactionResult createResult(
            TransactionRequest transactionRequest,
            TransactionStatus transactionStatus,
            String reason) {

        return new TransactionResult(
                transactionRequest.transactionId(),
                transactionRequest.accountId(),
                transactionRequest.amount(),
                transactionRequest.type(),
                transactionStatus,
                reason);
    }
}