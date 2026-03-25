-- =============================================================================
-- Authorization Service - Initial Data
-- Password for admin is: Admin@1234  (BCrypt hashed)
-- =============================================================================

INSERT INTO "auth".users (id, email, password, first_name, last_name, role, enabled)
VALUES (
    gen_random_uuid(),
    'admin@authservice.com',
    '$2a$12$RfCk2WFdOGP6VCbCr3QRCO/lNJvDlBxJ5lGXpJZ9vKkEb5H1.D0Tq',
    'Admin',
    'User',
    'ADMIN',
    true
)
ON CONFLICT (email) DO NOTHING;
