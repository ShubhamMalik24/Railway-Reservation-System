-- Fix orphaned bookings by assigning them to the admin user
-- First, let's see what users exist
SELECT id, email, role FROM users;

-- Update all bookings with user_id = 0 to be owned by the admin user (id = 2)
UPDATE booking 
SET user_id = (SELECT id FROM users WHERE role = 'ROLE_ADMIN' LIMIT 1) 
WHERE user_id = 0 OR user_id NOT IN (SELECT id FROM users);

-- Verify the fix
SELECT b.id, b.user_id, u.email, u.role 
FROM booking b 
LEFT JOIN users u ON b.user_id = u.id 
ORDER BY b.id;
