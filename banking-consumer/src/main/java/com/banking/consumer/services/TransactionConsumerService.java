
package com.banking.consumer.services;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.banking.consumer.dto.TransactionRequest;
import com.banking.consumer.dto.TransactionResult;
import com.banking.consumer.entities.TransactionEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
@Profile("!batch")
@RequiredArgsConstructor
public class TransactionConsumerService {

    private final JsonMapper jsonMapper;
    private final TransactionProcessingService transactionProcessingService;
    private final TransactionPersistenceService transactionPersistenceService;
    private final TransactionPersistenceCoordinator transactionPersistenceCoordinator;

    @KafkaListener(topics = "${app.kafka.topics.transaction-requests}")
    public void consumeTransaction(String message) {

        // Convert JSON to TransactionRequest.
        TransactionRequest transactionRequest = jsonMapper.readValue(message, TransactionRequest.class);

        log.info("Transaction received from Kafka. Transaction ID: " + transactionRequest.transactionId());

        // Check whether the transaction already exists.
        Optional<TransactionEntity> existingTransaction = transactionPersistenceService
                .findByTransactionId(transactionRequest.transactionId());

        if (existingTransaction.isPresent()) {

            if (isSameTransaction(existingTransaction.get(), transactionRequest)) {
                log.warn("Duplicate transaction ID detected. Transaction ID: " + transactionRequest.transactionId());
            } else {
                log.warn("Idempotency conflict detected. Transaction ID: " + transactionRequest.transactionId());
            }

            return;
        }

        // Process the transaction.
        TransactionResult transactionResult = transactionProcessingService.processTransaction(transactionRequest);

        try {
            transactionPersistenceCoordinator.saveTransactionAndOutbox(transactionResult);
            log.info(
                    "Transaction and outbox event committed to MySQL. Transaction ID: "
                            + transactionResult.transactionId());

        } catch (DataIntegrityViolationException exception) {

            if (!isDuplicateTransactionId(exception)) {
                throw exception;
            }

            Optional<TransactionEntity> concurrentTransaction = transactionPersistenceService.findByTransactionId(
                    transactionRequest.transactionId());

            if (concurrentTransaction.isEmpty()) {
                throw exception;
            }

            if (isSameTransaction(concurrentTransaction.get(), transactionRequest)) {
                log.warn(
                        "Concurrent duplicate transaction ID detected. Transaction ID: "
                                + transactionRequest.transactionId());
            } else {
                log.warn(
                        "Concurrent idempotency conflict detected. Transaction ID: "
                                + transactionRequest.transactionId());
            }
        }
    }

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
