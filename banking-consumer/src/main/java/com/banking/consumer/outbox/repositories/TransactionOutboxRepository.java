package com.banking.consumer.outbox.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.banking.consumer.outbox.entities.TransactionOutboxEntity;
import com.banking.consumer.outbox.enums.OutboxEventStatus;

public interface TransactionOutboxRepository
        extends JpaRepository<TransactionOutboxEntity, Long> {

    @Query("""
            SELECT e
            FROM TransactionOutboxEntity e
            WHERE e.status = :status
            ORDER BY e.createdAt ASC, e.id ASC
            """)
    List<TransactionOutboxEntity> findEventsByStatus(
            @Param("status") OutboxEventStatus status,
            Pageable pageable);
}