package com.banking.producer.kafka.producer;

import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.banking.producer.transaction.dtos.TransactionRequest;
import com.banking.producer.utils.LogFormatter;
import com.banking.producer.utils.enums.LogColor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

/**
 * Responsible for publishing transaction requests to Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionRequestKafkaProducer {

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
                                LogFormatter.formatBlock(
                                        "KAFKA PRODUCER",
                                        LogColor.CYAN,
                                        request.transactionId(),
                                        LogColor.RED.format("Failed to publish transaction"),
                                        transactionRequestsTopic),
                                exception);

                    } else {
                        log.info(LogFormatter.formatBlock(
                                "KAFKA PRODUCER",
                                LogColor.CYAN,
                                request.transactionId(),
                                "Transaction published successfully",
                                transactionRequestsTopic,
                                LogFormatter.formatField("Partition", result.getRecordMetadata().partition()),
                                LogFormatter.formatField("Offset", result.getRecordMetadata().offset())));
                    }
                });
    }
}
