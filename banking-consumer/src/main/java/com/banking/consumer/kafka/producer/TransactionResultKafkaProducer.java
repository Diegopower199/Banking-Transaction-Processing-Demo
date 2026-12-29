package com.banking.consumer.kafka.producer;

import java.util.concurrent.CompletableFuture;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@Profile("!batch")
@RequiredArgsConstructor
public class TransactionResultKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * Publishes the stored JSON payload of a Transactional Outbox event to Kafka,
     * using the transaction ID as the message key.
     */
    public CompletableFuture<SendResult<String, String>> sendTransactionResult(
            String topic, String transactionId, String payload) {

        return kafkaTemplate.send(topic, transactionId, payload);
    }
}
