-- Banking Transaction Processing Demo
-- Prepare test transactions for the last four completed days.
-- Day -3 intentionally has no test transactions.
-- Run only against the development database.
-- The batch-test identifiers are reserved for these fixtures.
-- No Kafka messages or outbox events are created by this script.

USE `banking_transactions`;

START TRANSACTION;

-- Remove only previously generated batch test transactions.
-- Includes the identifiers from the earlier seven-day fixture.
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

INSERT INTO `transactions`
    (`transaction_id`, `account_id`, `amount`, `type`, `status`, `reason`, `created_at`)
VALUES
    -- Four days ago.
    ('batch-test-000001', 1, 100.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
    ('batch-test-000002', 2, 250.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),

    -- Three days ago: intentionally no test transactions.

    -- Two days ago.
    ('batch-test-000003', 1, 150.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
    ('batch-test-000004', 3, -50.00, 'TRANSFER', 'REJECTED', 'Invalid amount', DATE_SUB(CURDATE(), INTERVAL 2 DAY)),

    -- Yesterday.
    ('batch-test-000005', 2, 350.00, 'TRANSFER', 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
    ('batch-test-000006', 3, 0.00, 'TRANSFER', 'REJECTED', 'Invalid amount', DATE_SUB(CURDATE(), INTERVAL 1 DAY));

COMMIT;

-- Verify the complete reporting period, including the empty day.
-- Expected counts on a clean development database: 2, 0, 2, 2.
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
