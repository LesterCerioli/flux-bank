-- 002_add_password_hash.sql
-- Adds password hash storage for local authentication.
-- Passwords are NEVER stored as plain text; only Argon2id/BCrypt hash is stored.

ALTER TABLE public.users
    ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255) NOT NULL DEFAULT '';

COMMENT ON COLUMN public.users.password_hash IS 'Encoded password hash (Argon2id/BCrypt). Never plain text.';
