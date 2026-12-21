
package com.banking.consumer.batch;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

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

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Profile("batch")
@RequiredArgsConstructor
public class TransactionReportRunner implements ApplicationRunner {

    private final JobOperator jobOperator;
    private final Job exportTransactionsJob;
    private final JobRepository jobRepository;

    @Value("${app.batch.first-report-date}")
    private String firstReportDate;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        log.info("Batch mode started. Checking transaction reports.");

        LocalDate startDate = LocalDate.parse(firstReportDate);

        LocalDate endDate = LocalDate.now(ZoneId.of("Europe/Madrid"))
                .minusDays(1);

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
                log.info("Starting transaction report for date: " + reportDate);

                JobExecution jobExecution = jobOperator.start(
                        exportTransactionsJob,
                        jobParameters);

                log.info("Report date: " + reportDate
                        + ", Job execution ID: " + jobExecution.getId()
                        + ", Status: " + jobExecution.getStatus());

            } else if (lastExecution.getStatus() == BatchStatus.COMPLETED) {
                Path reportPath = Path.of(
                        "batch-transaction-reports",
                        "transactions-" + reportDate + ".csv");

                if (Files.isRegularFile(reportPath)) {
                    log.info("Report already completed for date: " + reportDate);

                } else {
                    log.warn("CSV file missing for date: " + reportDate
                            + ". Starting report regeneration.");

                    JobParameters recoveryParameters = new JobParametersBuilder(jobParameters)
                            .addString("recoveryId", UUID.randomUUID().toString())
                            .toJobParameters();

                    JobExecution recoveryExecution = jobOperator.start(
                            exportTransactionsJob,
                            recoveryParameters);

                    log.info("Report regeneration for date: " + reportDate
                            + ", Status: " + recoveryExecution.getStatus());
                }
            } else {
                log.warn("Report date: " + reportDate
                        + ", Previous execution status: " + lastExecution.getStatus());
            }
        }
    }
}
