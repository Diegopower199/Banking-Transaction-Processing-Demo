package com.banking.producer.transaction.controller;

import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.producer.kafka.producer.TransactionRequestKafkaProducer;
import com.banking.producer.transaction.dtos.TransactionRequest;

import lombok.RequiredArgsConstructor;

/**
 * REST controller responsible for receiving banking transaction requests.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRequestKafkaProducer transactionRequestKafkaProducer;

    /**
     * Receives a banking transaction and publishes it to Kafka.
     *
     * @param request Transaction data received from the client.
     * @return Asynchronous HTTP response after Kafka acknowledges the message.
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createTransaction(
            @RequestBody TransactionRequest request) {

        return transactionRequestKafkaProducer.sendTransaction(request)
                .thenApply(result -> ResponseEntity.accepted()
                        .body("Transaction published to Kafka"));
    }
}
