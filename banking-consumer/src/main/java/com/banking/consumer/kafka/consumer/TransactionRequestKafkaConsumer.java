package com.banking.consumer.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.banking.consumer.transaction.dtos.TransactionRequest;
import com.banking.consumer.transaction.services.TransactionService;
import com.banking.consumer.utils.LogFormatter;
import com.banking.consumer.utils.enums.LogColor;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

/**
 * Receives transaction requests from Kafka and delegates processing to
 * {@link TransactionService}.
 */
@Component
@Profile("!batch")
@RequiredArgsConstructor
public class TransactionRequestKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger("TRANSACTION_BLOCK");

    @Value("${app.kafka.topics.transaction-requests}")
    private String transactionRequestsTopic;

    private final JsonMapper jsonMapper;
    private final TransactionService transactionService;

    @KafkaListener(topics = "${app.kafka.topics.transaction-requests}")
    public void consumeTransaction(ConsumerRecord<String, String> record) {

        TransactionRequest transactionRequest = jsonMapper.readValue(
                record.value(), TransactionRequest.class);

        log.info(LogFormatter.formatBlock(
                "KAFKA CONSUMER",
                LogColor.MAGENTA,
                transactionRequest.transactionId(),
                "Transaction received",
                transactionRequestsTopic,
                LogFormatter.formatField("Partition", record.partition()),
                LogFormatter.formatField("Offset", record.offset())));

        transactionService.handleTransaction(transactionRequest);
    }
}