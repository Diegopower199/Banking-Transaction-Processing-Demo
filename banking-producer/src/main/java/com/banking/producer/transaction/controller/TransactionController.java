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

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRequestKafkaProducer transactionRequestKafkaProducer;

    /**
     * HTTP 202 Accepted confirms publication to Kafka. Transaction approval is
     * determined asynchronously.
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createTransaction(
            @RequestBody TransactionRequest request) {

        return transactionRequestKafkaProducer.sendTransaction(request)
                .thenApply(result -> ResponseEntity.accepted()
                        .body("Transaction published to Kafka"));
    }
}
