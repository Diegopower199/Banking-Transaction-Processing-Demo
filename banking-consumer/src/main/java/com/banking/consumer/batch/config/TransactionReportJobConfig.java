
package com.banking.consumer.batch.config;

import java.time.LocalDateTime;
import java.util.Map;

import jakarta.persistence.EntityManagerFactory;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.banking.consumer.transaction.entities.TransactionEntity;

@Configuration
public class TransactionReportJobConfig {

    private static final int CHUNK_SIZE = 10;
    private static final int PAGE_SIZE = 10;

    /**
     * Configures the Job responsible for exporting transactions to a daily CSV
     * report.
     */
    @Bean
    public Job exportTransactionsJob(
            JobRepository jobRepository,
            Step exportTransactionsStep) {

        return new JobBuilder("exportTransactionsJob", jobRepository)
                .start(exportTransactionsStep)
                .build();
    }

    /**
     * Configures the Step that reads transactions and writes them to a CSV file
     * using chunk-oriented processing.
     */
    @Bean
    public Step exportTransactionsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JpaPagingItemReader<TransactionEntity> transactionReportReader,
            FlatFileItemWriter<TransactionEntity> transactionReportWriter) {

        return new StepBuilder("exportTransactionsStep", jobRepository)
                .<TransactionEntity, TransactionEntity>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(transactionReportReader)
                .writer(transactionReportWriter)
                .build();
    }

    /**
     * Configures a JPA reader to retrieve transactions within the reporting period.
     */
    @Bean
    @StepScope
    public JpaPagingItemReader<TransactionEntity> transactionReportReader(
            EntityManagerFactory entityManagerFactory,
            @Value("#{jobParameters['periodStart']}") String periodStart,
            @Value("#{jobParameters['periodEnd']}") String periodEnd) {

        return new JpaPagingItemReaderBuilder<TransactionEntity>()
                .name("transactionReportReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("""
                        SELECT t FROM TransactionEntity t
                        WHERE t.createdAt >= :periodStart
                          AND t.createdAt < :periodEnd
                        ORDER BY t.id
                        """)
                .parameterValues(Map.of(
                        "periodStart", LocalDateTime.parse(periodStart),
                        "periodEnd", LocalDateTime.parse(periodEnd)))
                .pageSize(PAGE_SIZE)
                .build();
    }

    /**
     * Configures a CSV writer for the specified reporting date.
     */
    @Bean
    @StepScope
    public FlatFileItemWriter<TransactionEntity> transactionReportWriter(
            @Value("#{jobParameters['periodStart']}") String periodStart) {

        String reportDate = LocalDateTime.parse(periodStart)
                .toLocalDate()
                .toString();

        return new FlatFileItemWriterBuilder<TransactionEntity>()
                .name("transactionReportWriter")
                .resource(new FileSystemResource(
                        "batch-transaction-reports/transactions-" + reportDate + ".csv"))
                .delimited()
                .delimiter(",")
                .quoteCharacter("\"")
                .names(
                        "id",
                        "transactionId",
                        "accountId",
                        "amount",
                        "type",
                        "status",
                        "reason",
                        "createdAt")
                .headerCallback(writer -> writer.write(
                        "id,transaction_id,account_id,amount,type,status,reason,created_at"))
                .build();
    }
}
