package com.banking.consumer.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.banking.consumer.dto.TransactionResult;
import com.banking.consumer.entities.TransactionEntity;
import com.banking.consumer.repositories.TransactionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionPersistenceService {

    private final TransactionRepository transactionRepository;

    public Optional<TransactionEntity> findByTransactionId(UUID transactionId) {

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

        log.info(
                "Transaction saved successfully. ID: {}, Transaction ID: {}, Status: {}",
                savedTransactionEntity.getId(),
                savedTransactionEntity.getTransactionId(),
                savedTransactionEntity.getStatus());
    }

}
