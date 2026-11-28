
package com.banking.consumer.services;

import java.util.Optional;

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

        log.info("Transaction received from Kafka: {}", transactionRequest);

        // Check whether the transaction already exists.
        Optional<TransactionEntity> existingTransaction = transactionPersistenceService
                .findByTransactionId(transactionRequest.transactionId());

        if (existingTransaction.isPresent()) {
            log.info(
                    "Duplicate transaction detected. Transaction ID: {}",
                    transactionRequest.transactionId());
            return;
        }

        // Process the transaction.
        TransactionResult transactionResult = transactionProcessingService.processTransaction(transactionRequest);

        log.info("Transaction processing result: {}", transactionResult);

        // Save the transaction and its pending outbox event atomically.
        transactionPersistenceCoordinator.saveTransactionAndOutbox(transactionResult);
    }
}
