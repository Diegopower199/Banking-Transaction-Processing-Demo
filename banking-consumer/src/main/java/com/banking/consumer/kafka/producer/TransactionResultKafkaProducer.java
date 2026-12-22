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
     * Publishes the stored transaction result to Kafka.
     *
     * @param topic Kafka topic.
     * @param transactionId Transaction identifier used as the message key.
     * @param payload Stored JSON payload.
     * @return Future containing the Kafka send result.
     */
    public CompletableFuture<SendResult<String, String>> sendTransactionResult(
            String topic, String transactionId, String payload) {

        return kafkaTemplate.send(topic, transactionId, payload);
    }
}
