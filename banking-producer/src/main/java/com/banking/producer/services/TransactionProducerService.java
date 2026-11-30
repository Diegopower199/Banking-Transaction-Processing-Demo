package com.banking.producer.services;

import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.banking.producer.dto.TransactionRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

/**
 * Service responsible for publishing banking transactions to Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionProducerService {

    @Value("${app.kafka.topics.transaction-requests}")
    private String transactionRequestsTopic;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    /**
     * Publishes a transaction request to the Kafka topic.
     *
     * @param request Transaction data to publish.
     * @return Future containing the Kafka send result.
     */
    public CompletableFuture<SendResult<String, String>> sendTransaction(
            TransactionRequest request) {

        String message = jsonMapper.writeValueAsString(request);
        String key = request.accountId().toString();

        return kafkaTemplate.send(transactionRequestsTopic, key, message)
                .whenComplete((result, exception) -> {

                    if (exception != null) {
                        log.error(
                                "Failed to publish transaction. Transaction ID: " + request.transactionId()
                                        + ", Topic: " + transactionRequestsTopic,
                                exception);
                    } else {
                        log.info(
                                "Transaction published successfully. Transaction ID: " + request.transactionId()
                                        + ", Topic: " + result.getRecordMetadata().topic()
                                        + ", Partition: " + result.getRecordMetadata().partition()
                                        + ", Offset: " + result.getRecordMetadata().offset());
                    }
                });
    }
}
