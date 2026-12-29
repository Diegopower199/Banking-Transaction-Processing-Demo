package com.banking.consumer.batch.runner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.banking.consumer.utils.LogFormatter;
import com.banking.consumer.utils.enums.LogColor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Launches daily transaction report jobs at startup in batch mode.
 */
@Slf4j
@Component
@Profile("batch")
@RequiredArgsConstructor
public class TransactionReportRunner implements ApplicationRunner {

    private static final Logger BATCH_LOG = LoggerFactory.getLogger("TRANSACTION_BLOCK");

    private final JobOperator jobOperator;
    private final Job exportTransactionsJob;
    private final JobRepository jobRepository;

    @Value("${app.batch.report-lookback-days}")
    private int reportLookbackDays;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // Report on full calendar days in Europe/Madrid, ending yesterday.
        LocalDate currentDate = LocalDate.now(ZoneId.of("Europe/Madrid"));

        LocalDate startDate = currentDate.minusDays(reportLookbackDays);
        LocalDate endDate = currentDate.minusDays(1);

        log.info("Batch mode started. Reporting period: {} to {}", startDate, endDate);

        for (LocalDate reportDate = startDate; !reportDate.isAfter(endDate); reportDate = reportDate.plusDays(1)) {

            LocalDateTime periodStart = reportDate.atStartOfDay();
            LocalDateTime periodEnd = periodStart.plusDays(1);

            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("periodStart", periodStart.toString())
                    .addString("periodEnd", periodEnd.toString())
                    .toJobParameters();

            JobExecution lastExecution = jobRepository.getLastJobExecution(
                    exportTransactionsJob.getName(),
                    jobParameters);

            if (lastExecution == null) {

                JobExecution jobExecution = jobOperator.start(
                        exportTransactionsJob,
                        jobParameters);

                logReportExecution(
                        reportDate,
                        "Transaction report execution",
                        jobExecution);

            } else if (lastExecution.getStatus() == BatchStatus.COMPLETED) {

                Path reportPath = Path.of(
                        "batch-transaction-reports",
                        "transactions-" + reportDate + ".csv");

                if (Files.isRegularFile(reportPath)) {

                    logReportExecution(
                            reportDate,
                            "Report already completed",
                            lastExecution);

                } else {

                    // A unique recoveryId creates a new job instance for the same period
                    // so the missing CSV can be regenerated after the original job completed.
                    JobParameters recoveryParameters = new JobParametersBuilder(jobParameters)
                            .addString("recoveryId", UUID.randomUUID().toString())
                            .toJobParameters();

                    JobExecution recoveryExecution = jobOperator.start(
                            exportTransactionsJob,
                            recoveryParameters);

                    logReportExecution(
                            reportDate,
                            "Report recovery execution",
                            recoveryExecution);
                }

            } else {
                logReportExecution(
                        reportDate,
                        "Previous execution incomplete",
                        lastExecution);
            }
        }
    }

    private void logReportExecution(
            LocalDate reportDate,
            String message,
            JobExecution execution) {

        BatchStatus status = execution.getStatus();

        LogColor statusColor = LogColor.YELLOW;

        if (status == BatchStatus.COMPLETED) {
            statusColor = LogColor.GREEN;
        } else if (status == BatchStatus.FAILED) {
            statusColor = LogColor.RED;
        }

        String logMessage = LogFormatter.formatBatchBlock(
                LogFormatter.formatField("Report date", reportDate),
                LogFormatter.formatField("Message", message),
                LogFormatter.formatField("Execution ID", execution.getId()),
                LogFormatter.formatField("Status", statusColor.format(status.name())));

        if (status == BatchStatus.COMPLETED) {
            BATCH_LOG.info(logMessage);
        } else {
            BATCH_LOG.warn(logMessage);
        }
    }
}