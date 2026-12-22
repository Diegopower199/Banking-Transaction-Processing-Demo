-- Banking Transaction Processing Demo
-- DANGER: permanently removes all application data and Spring Batch history.
-- Stop banking-producer, banking-consumer and any active batch job before running.
-- Execute as a database administrator. Run create_tables.sql afterward.
-- The database itself and its users are preserved.

USE `banking_transactions`;

-- Transactional Outbox and transactions.
DROP TABLE IF EXISTS `transaction_outbox`;
DROP TABLE IF EXISTS `transactions`;

-- Spring Batch metadata: drop child tables before their parents.
DROP TABLE IF EXISTS `batch_step_execution_context`;
DROP TABLE IF EXISTS `batch_step_execution`;
DROP TABLE IF EXISTS `batch_job_execution_context`;
DROP TABLE IF EXISTS `batch_job_execution_params`;
DROP TABLE IF EXISTS `batch_job_execution`;
DROP TABLE IF EXISTS `batch_job_instance`;

-- Spring Batch sequence tables.
DROP TABLE IF EXISTS `batch_step_execution_seq`;
DROP TABLE IF EXISTS `batch_job_execution_seq`;
DROP TABLE IF EXISTS `batch_job_instance_seq`;
