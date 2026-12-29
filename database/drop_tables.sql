-- WARNING: Permanently deletes all application and Spring Batch tables.
-- Stop both applications before running this script.

USE `banking_transactions`;

-- Transactional Outbox and transactions
DROP TABLE IF EXISTS `transaction_outbox`;
DROP TABLE IF EXISTS `transactions`;

-- Spring Batch metadata
-- Drop child tables first to respect foreign key constraints.
DROP TABLE IF EXISTS `batch_step_execution_context`;
DROP TABLE IF EXISTS `batch_step_execution`;
DROP TABLE IF EXISTS `batch_job_execution_context`;
DROP TABLE IF EXISTS `batch_job_execution_params`;
DROP TABLE IF EXISTS `batch_job_execution`;
DROP TABLE IF EXISTS `batch_job_instance`;

-- Spring Batch sequences
DROP TABLE IF EXISTS `batch_step_execution_seq`;
DROP TABLE IF EXISTS `batch_job_execution_seq`;
DROP TABLE IF EXISTS `batch_job_instance_seq`;
