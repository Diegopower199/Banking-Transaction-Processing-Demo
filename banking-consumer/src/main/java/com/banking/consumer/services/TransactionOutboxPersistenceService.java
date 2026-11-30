package com.banking.consumer.services;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.banking.consumer.dto.TransactionResult;
import com.banking.consumer.entities.TransactionOutboxEntity;
import com.banking.consumer.repositories.TransactionOutboxRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionOutboxPersistenceService {

    private final TransactionOutboxRepository transactionOutboxRepository;
    private final JsonMapper jsonMapper;

    @Value("${app.kafka.topics.transaction-results}")
    private String transactionResultsTopic;

    public void createPendingEvent(TransactionResult transactionResult) {
        String eventPayload = jsonMapper.writeValueAsString(transactionResult);

        TransactionOutboxEntity transactionOutboxEvent = new TransactionOutboxEntity();
        transactionOutboxEvent.setEventId(UUID.randomUUID());
        transactionOutboxEvent.setTransactionId(transactionResult.transactionId());
        transactionOutboxEvent.setTopic(transactionResultsTopic);
        transactionOutboxEvent.setPayload(eventPayload);

        TransactionOutboxEntity savedTransactionOutboxEvent = transactionOutboxRepository.save(transactionOutboxEvent);

        log.info(
                "Outbox event created. Event ID: " + savedTransactionOutboxEvent.getEventId()
                        + ", Transaction ID: " + savedTransactionOutboxEvent.getTransactionId()
                        + ", Status: " + savedTransactionOutboxEvent.getStatus());
    }
}
