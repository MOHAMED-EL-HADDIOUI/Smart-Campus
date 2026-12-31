-- Disable predictable demo accounts outside the development/local profiles.
-- V9__seed_data.sql is an existing migration and is intentionally not rewritten;
-- this forward-only migration safely neutralizes its demo logins in other environments.
DO $migration$
BEGIN
    IF lower('${seed_demo_users}') <> 'true' THEN
        UPDATE users
           SET enabled = false
         WHERE (username = 'admin' AND email = 'admin@univ.ma')
            OR (username = 'head' AND email = 'head@univ.ma')
            OR (username = 'coord' AND email = 'coord@univ.ma');
    END IF;
END
$migration$;
