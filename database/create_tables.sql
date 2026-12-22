-- Banking Transaction Processing Demo
-- Create the database and initialize the application and Spring Batch tables.
-- Run as a database administrator on a new database or after drop_tables.sql.
-- Existing tables are not replaced. Application credentials are configured separately.

CREATE DATABASE IF NOT EXISTS `banking_transactions`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `banking_transactions`;

-- =========================================================
-- Transactions
-- =========================================================

CREATE TABLE `transactions` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `transaction_id` VARCHAR(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `account_id` BIGINT DEFAULT NULL,
    `amount` DECIMAL(19,2) DEFAULT NULL,
    `type` VARCHAR(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `status` VARCHAR(20) COLLATE utf8mb4_unicode_ci NOT NULL,
    `reason` VARCHAR(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_transactions_transaction_id` (`transaction_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- Transactional Outbox
-- =========================================================

CREATE TABLE `transaction_outbox` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `event_id` VARCHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    `transaction_id` VARCHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    `topic` VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `payload` LONGTEXT COLLATE utf8mb4_unicode_ci NOT NULL,
    `status` VARCHAR(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
    `attempts` INT NOT NULL DEFAULT '0',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `published_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_transaction_outbox_event_id` (`event_id`),
    UNIQUE KEY `uq_transaction_outbox_transaction_topic` (`transaction_id`, `topic`),
    KEY `idx_transaction_outbox_status_created` (`status`, `created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- Spring Batch: job and step metadata
-- =========================================================

CREATE TABLE `batch_job_instance` (
    `JOB_INSTANCE_ID` BIGINT NOT NULL,
    `VERSION` BIGINT DEFAULT NULL,
    `JOB_NAME` VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `JOB_KEY` VARCHAR(32) COLLATE utf8mb4_unicode_ci NOT NULL,
    PRIMARY KEY (`JOB_INSTANCE_ID`),
    UNIQUE KEY `JOB_INST_UN` (`JOB_NAME`, `JOB_KEY`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `batch_job_execution` (
    `JOB_EXECUTION_ID` BIGINT NOT NULL,
    `VERSION` BIGINT DEFAULT NULL,
    `JOB_INSTANCE_ID` BIGINT NOT NULL,
    `CREATE_TIME` DATETIME(6) NOT NULL,
    `START_TIME` DATETIME(6) DEFAULT NULL,
    `END_TIME` DATETIME(6) DEFAULT NULL,
    `STATUS` VARCHAR(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `EXIT_CODE` VARCHAR(2500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `EXIT_MESSAGE` VARCHAR(2500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `LAST_UPDATED` DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (`JOB_EXECUTION_ID`),
    KEY `JOB_INST_EXEC_FK` (`JOB_INSTANCE_ID`),
    CONSTRAINT `JOB_INST_EXEC_FK` FOREIGN KEY (`JOB_INSTANCE_ID`)
        REFERENCES `batch_job_instance` (`JOB_INSTANCE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `batch_job_execution_params` (
    `JOB_EXECUTION_ID` BIGINT NOT NULL,
    `PARAMETER_NAME` VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `PARAMETER_TYPE` VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `PARAMETER_VALUE` VARCHAR(2500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `IDENTIFYING` CHAR(1) COLLATE utf8mb4_unicode_ci NOT NULL,
    KEY `JOB_EXEC_PARAMS_FK` (`JOB_EXECUTION_ID`),
    CONSTRAINT `JOB_EXEC_PARAMS_FK` FOREIGN KEY (`JOB_EXECUTION_ID`)
        REFERENCES `batch_job_execution` (`JOB_EXECUTION_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `batch_job_execution_context` (
    `JOB_EXECUTION_ID` BIGINT NOT NULL,
    `SHORT_CONTEXT` VARCHAR(2500) COLLATE utf8mb4_unicode_ci NOT NULL,
    `SERIALIZED_CONTEXT` TEXT COLLATE utf8mb4_unicode_ci,
    PRIMARY KEY (`JOB_EXECUTION_ID`),
    CONSTRAINT `JOB_EXEC_CTX_FK` FOREIGN KEY (`JOB_EXECUTION_ID`)
        REFERENCES `batch_job_execution` (`JOB_EXECUTION_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `batch_step_execution` (
    `STEP_EXECUTION_ID` BIGINT NOT NULL,
    `VERSION` BIGINT NOT NULL,
    `STEP_NAME` VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `JOB_EXECUTION_ID` BIGINT NOT NULL,
    `CREATE_TIME` DATETIME(6) NOT NULL,
    `START_TIME` DATETIME(6) DEFAULT NULL,
    `END_TIME` DATETIME(6) DEFAULT NULL,
    `STATUS` VARCHAR(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `COMMIT_COUNT` BIGINT DEFAULT NULL,
    `READ_COUNT` BIGINT DEFAULT NULL,
    `FILTER_COUNT` BIGINT DEFAULT NULL,
    `WRITE_COUNT` BIGINT DEFAULT NULL,
    `READ_SKIP_COUNT` BIGINT DEFAULT NULL,
    `WRITE_SKIP_COUNT` BIGINT DEFAULT NULL,
    `PROCESS_SKIP_COUNT` BIGINT DEFAULT NULL,
    `ROLLBACK_COUNT` BIGINT DEFAULT NULL,
    `EXIT_CODE` VARCHAR(2500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `EXIT_MESSAGE` VARCHAR(2500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `LAST_UPDATED` DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (`STEP_EXECUTION_ID`),
    KEY `JOB_EXEC_STEP_FK` (`JOB_EXECUTION_ID`),
    CONSTRAINT `JOB_EXEC_STEP_FK` FOREIGN KEY (`JOB_EXECUTION_ID`)
        REFERENCES `batch_job_execution` (`JOB_EXECUTION_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `batch_step_execution_context` (
    `STEP_EXECUTION_ID` BIGINT NOT NULL,
    `SHORT_CONTEXT` VARCHAR(2500) COLLATE utf8mb4_unicode_ci NOT NULL,
    `SERIALIZED_CONTEXT` TEXT COLLATE utf8mb4_unicode_ci,
    PRIMARY KEY (`STEP_EXECUTION_ID`),
    CONSTRAINT `STEP_EXEC_CTX_FK` FOREIGN KEY (`STEP_EXECUTION_ID`)
        REFERENCES `batch_step_execution` (`STEP_EXECUTION_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- Spring Batch: sequence tables and initial values
-- =========================================================

CREATE TABLE `batch_job_instance_seq` (
    `ID` BIGINT NOT NULL,
    `UNIQUE_KEY` CHAR(1) COLLATE utf8mb4_unicode_ci NOT NULL,
    UNIQUE KEY `UNIQUE_KEY_UN` (`UNIQUE_KEY`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `batch_job_instance_seq` (`ID`, `UNIQUE_KEY`) VALUES (0, '0');

CREATE TABLE `batch_job_execution_seq` (
    `ID` BIGINT NOT NULL,
    `UNIQUE_KEY` CHAR(1) COLLATE utf8mb4_unicode_ci NOT NULL,
    UNIQUE KEY `UNIQUE_KEY_UN` (`UNIQUE_KEY`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `batch_job_execution_seq` (`ID`, `UNIQUE_KEY`) VALUES (0, '0');

CREATE TABLE `batch_step_execution_seq` (
    `ID` BIGINT NOT NULL,
    `UNIQUE_KEY` CHAR(1) COLLATE utf8mb4_unicode_ci NOT NULL,
    UNIQUE KEY `UNIQUE_KEY_UN` (`UNIQUE_KEY`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `batch_step_execution_seq` (`ID`, `UNIQUE_KEY`) VALUES (0, '0');
