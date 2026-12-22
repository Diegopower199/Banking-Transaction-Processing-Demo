package com.banking.consumer.transaction.services;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.banking.consumer.transaction.dtos.TransactionRequest;
import com.banking.consumer.transaction.dtos.TransactionResult;
import com.banking.consumer.transaction.enums.TransactionStatus;
import com.banking.consumer.transaction.enums.TransactionType;
import com.banking.consumer.utils.LogFormatter;
import com.banking.consumer.utils.enums.LogColor;

@Service
public class TransactionValidationService {

    private static final Logger log = LoggerFactory.getLogger("TRANSACTION_BLOCK");

    public TransactionResult validateTransaction(TransactionRequest transactionRequest) {

        // Validate account ID.
        if (transactionRequest.accountId() == null || transactionRequest.accountId() <= 0) {
            return createResult(
                    transactionRequest,
                    TransactionStatus.REJECTED,
                    "Invalid account ID");
        }

        // Validate transaction amount.
        if (transactionRequest.amount() == null ||
                transactionRequest.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return createResult(
                    transactionRequest,
                    TransactionStatus.REJECTED,
                    "Invalid amount");
        }

        // Validate transaction type.
        if (!TransactionType.TRANSFER.name().equals(transactionRequest.type())) {
            return createResult(
                    transactionRequest,
                    TransactionStatus.REJECTED,
                    "Invalid transaction type");
        }

        return createResult(transactionRequest, TransactionStatus.APPROVED, null);
    }

    private TransactionResult createResult(
            TransactionRequest transactionRequest,
            TransactionStatus transactionStatus,
            String reason) {

        if (transactionStatus == TransactionStatus.REJECTED) {
            log.warn(LogFormatter.formatBlock(
                    "TRANSACTION VALIDATION",
                    LogColor.RED,
                    transactionRequest.transactionId(),
                    "Transaction validation failed",
                    null,
                    LogFormatter.formatField("Status", LogColor.RED.format(transactionStatus.name())),
                    LogFormatter.formatField("Reason", reason)));
        }

        return new TransactionResult(
                transactionRequest.transactionId(),
                transactionRequest.accountId(),
                transactionRequest.amount(),
                transactionRequest.type(),
                transactionStatus,
                reason);
    }
}
