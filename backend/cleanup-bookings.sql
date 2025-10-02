-- Clean up invalid booking statuses
UPDATE booking SET status = 'CANCELLED' WHERE status = 'PENDING_PAYMENT';
UPDATE booking SET status = 'CANCELLED' WHERE status NOT IN ('BOOKED', 'WAITING', 'CANCELLED');

-- Check the results
SELECT id, status, COUNT(*) as count FROM booking GROUP BY status;