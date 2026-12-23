-- Remove obsolete role definitions
DELETE FROM app_roles
WHERE name IN (
    'ROLE_ADMIN',
    'ROLE_EMPLOYEE',
    'ROLE_PROJECT_MANAGER',
    'ROLE_DEVELOPER',
    'ROLE_TESTER',
    'ROLE_BUSINESS_ANALYST'
);

-- Insert the correct global roles
INSERT INTO app_roles (name, description)
VALUES
    ('PLATFORM_ADMIN', 'Global platform administrator'),
    ('EMPLOYEE', 'Standard enterprise employee')
ON CONFLICT (name) DO NOTHING;