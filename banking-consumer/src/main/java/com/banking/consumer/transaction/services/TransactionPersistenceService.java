package com.banking.consumer.transaction.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.banking.consumer.transaction.repositories.TransactionRepository;
import com.banking.consumer.transaction.dtos.TransactionResult;
import com.banking.consumer.transaction.entities.TransactionEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionPersistenceService {

    private final TransactionRepository transactionRepository;

    public Optional<TransactionEntity> findByTransactionId(String transactionId) {

        if (transactionId == null) {
            throw new IllegalArgumentException("Transaction ID cannot be null");
        }

        return transactionRepository.findByTransactionId(transactionId);
    }

    public void saveTransaction(TransactionResult transactionResult) {

        // Map the transaction result to a JPA entity.
        TransactionEntity transactionEntity = new TransactionEntity();

        transactionEntity.setTransactionId(transactionResult.transactionId());
        transactionEntity.setAccountId(transactionResult.accountId());
        transactionEntity.setAmount(transactionResult.amount());
        transactionEntity.setType(transactionResult.type());
        transactionEntity.setStatus(transactionResult.status());
        transactionEntity.setReason(transactionResult.reason());

        // Persist the transaction and flush changes to MySQL.
        TransactionEntity savedTransactionEntity = transactionRepository.saveAndFlush(transactionEntity);

        log.debug(
                "Transaction flushed to MySQL. Transaction ID: " + savedTransactionEntity.getTransactionId()
                        + ", MySQL ID: " + savedTransactionEntity.getId()
                        + ", Status: " + savedTransactionEntity.getStatus());
    }

}
