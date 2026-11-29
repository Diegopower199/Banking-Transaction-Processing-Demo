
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

    @Value("${app.outbox.max-attempts:5}")
    private int maxAttempts;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay-ms:5000}")
    public void publishPendingEvents() {

        List<TransactionOutboxEntity> pendingTransactionOutboxEvents = transactionOutboxRepository.findEventsByStatus(
                OutboxEventStatus.PENDING,
                PageRequest.of(0, batchSize));

        for (TransactionOutboxEntity transactionOutboxEvent : pendingTransactionOutboxEvents) {

            // Stop processing events that have reached the retry limit.
            if (transactionOutboxEvent.getAttempts() >= maxAttempts) {
                transactionOutboxEvent.setStatus(OutboxEventStatus.FAILED);
                transactionOutboxRepository.save(transactionOutboxEvent);
                continue;
            }

            // Register the publication attempt before sending to Kafka.
            transactionOutboxEvent.setAttempts(
                    transactionOutboxEvent.getAttempts() + 1);

            transactionOutboxRepository.save(transactionOutboxEvent);

            try {
                // Publish the event to Kafka and wait for confirmation.
                kafkaTemplate.send(
                        transactionOutboxEvent.getTopic(),
                        transactionOutboxEvent.getTransactionId().toString(),
                        transactionOutboxEvent.getPayload()).join();

            } catch (Exception exception) {

                // Mark the event as FAILED after the final unsuccessful attempt.
                if (transactionOutboxEvent.getAttempts() >= maxAttempts) {
                    transactionOutboxEvent.setStatus(OutboxEventStatus.FAILED);
                    transactionOutboxRepository.save(transactionOutboxEvent);
                }

                log.error(
                        "Failed to publish outbox event. Event ID: {}. Attempt: {}/{}",
                        transactionOutboxEvent.getEventId(),
                        transactionOutboxEvent.getAttempts(),
                        maxAttempts,
                        exception);

                continue;
            }

            // Mark the event as published after Kafka confirms the send.
            transactionOutboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
            transactionOutboxEvent.setPublishedAt(LocalDateTime.now());

            transactionOutboxRepository.save(transactionOutboxEvent);

            log.info(
                    "Outbox event published successfully. Event ID: {}",
                    transactionOutboxEvent.getEventId());
        }
    }

}
