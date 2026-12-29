package com.banking.consumer.transaction.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.consumer.outbox.services.TransactionOutboxPersistenceService;
import com.banking.consumer.transaction.dtos.TransactionResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionPersistenceCoordinator {

    private final TransactionPersistenceService transactionPersistenceService;
    private final TransactionOutboxPersistenceService transactionOutboxPersistenceService;

    /**
     * Commits the transaction result and its outbox event atomically so every
     * committed result has a durable event for later publication.
     */
    @Transactional
    public void saveTransactionAndOutbox(TransactionResult transactionResult) {

        transactionPersistenceService.saveTransaction(transactionResult);

        transactionOutboxPersistenceService.createPendingEvent(transactionResult);

        log.debug(
                "Transaction and outbox event ready for commit. Transaction ID: "
                        + transactionResult.transactionId());
    }
}
