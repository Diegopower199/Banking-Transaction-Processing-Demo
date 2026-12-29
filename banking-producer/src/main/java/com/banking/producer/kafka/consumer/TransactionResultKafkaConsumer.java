package com.banking.producer.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.banking.producer.transaction.dtos.TransactionResult;
import com.banking.producer.utils.LogFormatter;
import com.banking.producer.utils.enums.LogColor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

/**
 * Consumes transaction results from Kafka and logs their final status.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionResultKafkaConsumer {

    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";

    @Value("${app.kafka.topics.transaction-results}")
    private String transactionResultsTopic;

    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "${app.kafka.topics.transaction-results}")
    public void consumeTransactionResult(ConsumerRecord<String, String> record) {

        TransactionResult transactionResult = jsonMapper.readValue(record.value(), TransactionResult.class);

        String status = transactionResult.status();

        String coloredStatus = switch (status) {
            case STATUS_APPROVED -> LogColor.GREEN.format(status);
            case STATUS_REJECTED -> LogColor.RED.format(status);
            case null, default -> status;
        };

        String reason = transactionResult.reason();

        String logMessage = LogFormatter.formatBlock(
                "KAFKA CONSUMER",
                LogColor.MAGENTA,
                transactionResult.transactionId(),
                "Transaction result received",
                transactionResultsTopic,
                LogFormatter.formatField("Partition", String.valueOf(record.partition())),
                LogFormatter.formatField("Offset", String.valueOf(record.offset())),
                LogFormatter.formatField("Status", coloredStatus),
                reason == null || reason.isBlank() ? "" : LogFormatter.formatField("Reason", reason));

        if (STATUS_APPROVED.equals(status) || STATUS_REJECTED.equals(status)) {
            log.info(logMessage);
        } else {
            log.warn(logMessage);
        }
    }
}