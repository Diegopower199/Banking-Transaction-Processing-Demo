package com.banking.consumer.transaction.services;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.banking.consumer.transaction.dtos.TransactionRequest;
import com.banking.consumer.transaction.dtos.TransactionResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Profile("!batch")
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionIdempotencyService transactionIdempotencyService;
    private final TransactionValidationService transactionValidationService;
    private final TransactionPersistenceCoordinator transactionPersistenceCoordinator;

    public void handleTransaction(TransactionRequest transactionRequest) {

        // Check whether the transaction already exists.
        if (transactionIdempotencyService.checkExistingTransaction(transactionRequest)) {
            return;
        }

        // Validate the transaction.
        TransactionResult transactionResult = transactionValidationService.validateTransaction(transactionRequest);

        try {

            // Persist the transaction and its outbox event.
            transactionPersistenceCoordinator.saveTransactionAndOutbox(transactionResult);

            log.debug(
                    "Transaction and outbox event committed to MySQL. Transaction ID: "
                            + transactionResult.transactionId());

        } catch (DataIntegrityViolationException exception) {

            // Handle concurrent duplicate transactions.
            transactionIdempotencyService.handleConcurrentDuplicate(
                    transactionRequest, exception);
        }
    }
}