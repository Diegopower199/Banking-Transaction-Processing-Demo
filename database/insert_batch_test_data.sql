-- Generate test transactions for the last four completed days.
-- Development only. One day intentionally has no test transactions.
-- No Kafka messages or outbox events are created.

USE `banking_transactions`;

START TRANSACTION;

-- Fixture cleanup
-- Deletes transactions with reserved IDs, including IDs from the earlier seven-day fixture.
DELETE FROM `transactions`
WHERE `transaction_id` IN (
    'batch-test-000001', 'batch-test-000002',
    'batch-test-000003', 'batch-test-000004',
    'batch-test-000005', 'batch-test-000006',
    'batch-test-000007', 'batch-test-000008',
    'batch-test-000009', 'batch-test-000010',
    'batch-test-000011', 'batch-test-000012',
    'batch-test-000013', 'batch-test-000014'
);

-- Test transactions
INSERT INTO `transactions`
    (`transaction_id`, `account_id`, `amount`, `type`, `status`, `reason`, `created_at`)
VALUES
    -- Four days ago
    ('batch-test-000001', 1, 100.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
    ('batch-test-000002', 2, 250.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),

    -- Three days ago is intentionally left empty in this fixture.

    -- Two days ago
    ('batch-test-000003', 1, 150.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
    ('batch-test-000004', 3, -50.00, 'TRANSFER', 'REJECTED', 'Invalid amount', DATE_SUB(CURDATE(), INTERVAL 2 DAY)),

    -- Yesterday
    ('batch-test-000005', 2, 350.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
    ('batch-test-000006', 3, 0.00, 'TRANSFER', 'REJECTED', 'Invalid amount', DATE_SUB(CURDATE(), INTERVAL 1 DAY));

COMMIT;

-- Verify the reporting period
-- On a clean development database, expect counts of 2, 0, 2, 2 from oldest to newest.
SELECT
    dates.report_date,
    COUNT(t.id) AS total_transactions
FROM (
    SELECT DATE_SUB(CURDATE(), INTERVAL 4 DAY) AS report_date
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 3 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 2 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 1 DAY)
) AS dates
LEFT JOIN `transactions` AS t
    ON t.created_at >= dates.report_date
    AND t.created_at < DATE_ADD(dates.report_date, INTERVAL 1 DAY)
GROUP BY dates.report_date
ORDER BY dates.report_date;
