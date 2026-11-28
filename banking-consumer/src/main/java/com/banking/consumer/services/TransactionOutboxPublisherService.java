
package com.banking.consumer.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.banking.consumer.entities.TransactionOutboxEntity;
import com.banking.consumer.enums.OutboxEventStatus;
import com.banking.consumer.repositories.TransactionOutboxRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionOutboxPublisherService {

    private final TransactionOutboxRepository transactionOutboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.outbox.batch-size:20}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay-ms:5000}")
    public void publishPendingEvents() {

        // Retrieve a limited batch of pending events.
        List<TransactionOutboxEntity> pendingTransactionOutboxEvents = transactionOutboxRepository.findEventsByStatus(
                OutboxEventStatus.PENDING,
                PageRequest.of(0, batchSize));

        // Process each pending event.
        for (TransactionOutboxEntity transactionOutboxEvent : pendingTransactionOutboxEvents) {

            try {
                // Register a new publication attempt.
                transactionOutboxEvent.setAttempts(transactionOutboxEvent.getAttempts() + 1);
                transactionOutboxRepository.save(transactionOutboxEvent);

                // Publish the stored JSON payload to Kafka.
                kafkaTemplate.send(
                        transactionOutboxEvent.getTopic(),
                        transactionOutboxEvent.getTransactionId().toString(),
                        transactionOutboxEvent.getPayload()).join();

                // Mark the event as published after Kafka confirms it.
                transactionOutboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
                transactionOutboxEvent.setPublishedAt(LocalDateTime.now());

                transactionOutboxRepository.save(transactionOutboxEvent);

                log.info(
                        "Outbox event published successfully. Event ID: {}",
                        transactionOutboxEvent.getEventId());

            } catch (Exception exception) {
                log.error(
                        "Failed to publish outbox event. Event ID: {}",
                        transactionOutboxEvent.getEventId(),
                        exception);
            }
        }
    }
}
