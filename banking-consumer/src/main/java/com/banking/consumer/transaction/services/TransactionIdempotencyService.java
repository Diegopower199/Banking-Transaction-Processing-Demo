package com.banking.consumer.transaction.services;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.banking.consumer.transaction.dtos.TransactionRequest;
import com.banking.consumer.transaction.entities.TransactionEntity;
import com.banking.consumer.utils.LogFormatter;
import com.banking.consumer.utils.enums.LogColor;

import lombok.RequiredArgsConstructor;

@Service
@Profile("!batch")
@RequiredArgsConstructor
public class TransactionIdempotencyService {

    private static final Logger log = LoggerFactory.getLogger("TRANSACTION_BLOCK");

    private final TransactionPersistenceService transactionPersistenceService;

    /**
     * Checks whether the transaction has already been processed.
     *
     * @return true if the transaction ID already exists.
     */
    public boolean checkExistingTransaction(TransactionRequest transactionRequest) {

        Optional<TransactionEntity> existingTransaction = transactionPersistenceService
                .findByTransactionId(transactionRequest.transactionId());

        if (existingTransaction.isEmpty()) {
            return false;
        }

        if (isSameTransaction(existingTransaction.get(), transactionRequest)) {
            log.warn(LogFormatter.formatBlock(
                    "DUPLICATE TRANSACTION",
                    LogColor.YELLOW,
                    transactionRequest.transactionId(),
                    "Duplicate transaction ID detected",
                    null,
                    LogFormatter.formatField("Reason", "Transaction ID already exists with the same data"),
                    LogFormatter.formatField("Action", "Transaction ignored")));
        } else {
            log.warn(LogFormatter.formatBlock(
                    "IDEMPOTENCY CONFLICT",
                    LogColor.RED,
                    transactionRequest.transactionId(),
                    "Idempotency conflict detected",
                    null,
                    LogFormatter.formatField("Reason", "Transaction ID already exists with different data"),
                    LogFormatter.formatField("Action", "Transaction ignored")));
        }

        return true;
    }

    /**
     * Handles duplicate transaction IDs detected during concurrent processing.
     */
    public void handleConcurrentDuplicate(
            TransactionRequest transactionRequest,
            DataIntegrityViolationException exception) {

        if (!isDuplicateTransactionId(exception)) {
            throw exception;
        }

        Optional<TransactionEntity> existingTransaction = transactionPersistenceService
                .findByTransactionId(transactionRequest.transactionId());

        if (existingTransaction.isEmpty()) {
            throw exception;
        }

        if (isSameTransaction(existingTransaction.get(), transactionRequest)) {
            log.warn(LogFormatter.formatBlock(
                    "DUPLICATE TRANSACTION",
                    LogColor.YELLOW,
                    transactionRequest.transactionId(),
                    "Concurrent duplicate transaction ID detected",
                    null,
                    LogFormatter.formatField("Reason", "Transaction ID already exists with the same data"),
                    LogFormatter.formatField("Action", "Transaction ignored")));
        } else {
            log.warn(LogFormatter.formatBlock(
                    "IDEMPOTENCY CONFLICT",
                    LogColor.RED,
                    transactionRequest.transactionId(),
                    "Concurrent idempotency conflict detected",
                    null,
                    LogFormatter.formatField("Reason", "Transaction ID already exists with different data"),
                    LogFormatter.formatField("Action", "Transaction ignored")));
        }
    }

    /**
     * Checks whether both transactions contain the same business data.
     */
    private boolean isSameTransaction(
            TransactionEntity existingTransaction,
            TransactionRequest transactionRequest) {

        boolean sameAccount = Objects.equals(
                existingTransaction.getAccountId(),
                transactionRequest.accountId());

        boolean sameType = Objects.equals(
                existingTransaction.getType(),
                transactionRequest.type());

        BigDecimal existingAmount = existingTransaction.getAmount();
        BigDecimal requestedAmount = transactionRequest.amount();

        boolean sameAmount = Objects.equals(existingAmount, requestedAmount);

        if (existingAmount != null && requestedAmount != null) {
            sameAmount = existingAmount.compareTo(requestedAmount) == 0;
        }

        return sameAccount && sameType && sameAmount;
    }

    /**
     * Checks whether the exception was caused by a duplicate transaction ID.
     */
    private boolean isDuplicateTransactionId(DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException constraintViolation) {
                return "uq_transactions_transaction_id"
                        .equals(constraintViolation.getConstraintName());
            }

            cause = cause.getCause();
        }

        return false;
    }
}
