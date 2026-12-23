-- V2.1: ALIGN USER TABLES WITH JPA ENTITIES
-- Enterprise Knowledge Copilot
-- 1. Rename users table
ALTER TABLE users RENAME TO app_users;

-- 2. Rename existing user columns
ALTER TABLE app_users
    RENAME COLUMN password TO password_hash;

ALTER TABLE app_users
    RENAME COLUMN enabled TO is_active;

-- 3. Add columns required by AppUser
ALTER TABLE app_users
    ADD COLUMN employee_code VARCHAR(50),
    ADD COLUMN department VARCHAR(100),
    ADD COLUMN designation VARCHAR(100),
    ADD COLUMN full_name VARCHAR(150);
ALTER TABLE app_users
    ADD CONSTRAINT uk_app_users_employee_code UNIQUE (employee_code);
-- 4. Populate full_name from the existing first_name and last_name
UPDATE app_users
SET full_name = TRIM(CONCAT_WS(' ', first_name, last_name));

-- 5. Make full_name mandatory
ALTER TABLE app_users
    ALTER COLUMN full_name SET NOT NULL;

-- 6. Remove columns not present in AppUser
ALTER TABLE app_users
    DROP COLUMN first_name,
    DROP COLUMN last_name,
    DROP COLUMN account_non_locked,
    DROP COLUMN created_by,
    DROP COLUMN updated_by;

-- 7. Rename roles table
ALTER TABLE roles RENAME TO app_roles;

-- END OF V2.1 MIGRATION