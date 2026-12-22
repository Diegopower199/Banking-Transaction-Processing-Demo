package com.banking.consumer.outbox.services;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.banking.consumer.kafka.producer.TransactionResultKafkaProducer;
import com.banking.consumer.outbox.entities.TransactionOutboxEntity;
import com.banking.consumer.outbox.enums.OutboxEventStatus;
import com.banking.consumer.outbox.repositories.TransactionOutboxRepository;
import com.banking.consumer.utils.LogFormatter;
import com.banking.consumer.utils.enums.LogColor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Profile("!batch")
@RequiredArgsConstructor
public class TransactionOutboxPublisherService {

    private static final Logger TRANSACTION_LOG = LoggerFactory.getLogger("TRANSACTION_BLOCK");

    private final TransactionOutboxRepository transactionOutboxRepository;
    private final TransactionResultKafkaProducer transactionResultKafkaProducer;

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

            String eventContext = "Event ID: " + transactionOutboxEvent.getEventId()
                    + ", Transaction ID: " + transactionOutboxEvent.getTransactionId()
                    + ", Topic: " + transactionOutboxEvent.getTopic();

            // Stop processing events that have reached the retry limit.
            if (transactionOutboxEvent.getAttempts() >= maxAttempts) {
                transactionOutboxEvent.setStatus(OutboxEventStatus.FAILED);
                transactionOutboxRepository.save(transactionOutboxEvent);

                log.error(
                        "Outbox event marked as failed. Retry limit already reached. " + eventContext
                                + ", Attempts: " + transactionOutboxEvent.getAttempts() + "/" + maxAttempts
                                + ", Status: " + transactionOutboxEvent.getStatus());

                continue;
            }

            // Register the publication attempt before sending to Kafka.
            transactionOutboxEvent.setAttempts(
                    transactionOutboxEvent.getAttempts() + 1);

            transactionOutboxRepository.save(transactionOutboxEvent);

            String attemptContext = eventContext
                    + ", Attempt: " + transactionOutboxEvent.getAttempts() + "/" + maxAttempts;

            log.debug("Publishing outbox event to Kafka. " + attemptContext);

            SendResult<String, String> sendResult;

            try {
                // Publish the event to Kafka and wait for confirmation.
                sendResult = transactionResultKafkaProducer.sendTransactionResult(
                        transactionOutboxEvent.getTopic(),
                        transactionOutboxEvent.getTransactionId(),
                        transactionOutboxEvent.getPayload()).join();

            } catch (Exception exception) {

                String errorType = NestedExceptionUtils.getMostSpecificCause(exception)
                        .getClass().getSimpleName();

                // Mark the event as FAILED after the final unsuccessful attempt.
                if (transactionOutboxEvent.getAttempts() >= maxAttempts) {

                    transactionOutboxEvent.setStatus(OutboxEventStatus.FAILED);
                    transactionOutboxRepository.save(transactionOutboxEvent);

                    log.error(
                            "Outbox event publication failed. Retry limit reached. " + attemptContext
                                    + ", Status: " + transactionOutboxEvent.getStatus()
                                    + ", Error type: " + errorType);

                } else {

                    log.warn(
                            "Outbox event publication failed. Will retry. " + attemptContext
                                    + ", Status: " + transactionOutboxEvent.getStatus()
                                    + ", Error type: " + errorType);
                }

                continue;
            }

            // Mark the event as published after Kafka confirms the send.
            transactionOutboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
            transactionOutboxEvent.setPublishedAt(LocalDateTime.now());

            transactionOutboxRepository.save(transactionOutboxEvent);

            TRANSACTION_LOG.info(LogFormatter.formatBlock(
                    "KAFKA PRODUCER",
                    LogColor.CYAN,
                    transactionOutboxEvent.getTransactionId(),
                    "Transaction result published",
                    transactionOutboxEvent.getTopic(),
                    LogFormatter.formatField("Partition", sendResult.getRecordMetadata().partition()),
                    LogFormatter.formatField("Offset", sendResult.getRecordMetadata().offset()),
                    LogFormatter.formatField("Attempt", transactionOutboxEvent.getAttempts() + "/" + maxAttempts),
                    LogFormatter.formatField("Status",
                            LogColor.GREEN.format(transactionOutboxEvent.getStatus().name()))));
        }
    }
}