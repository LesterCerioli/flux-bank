-- 004_accounts.sql
-- Flux Bank - public.accounts (dedicated script).
-- Keeps existing structure/data (plug-and-play). Ensures required columns exist:
-- id, agency_id (FK -> public.agencies.id), account_number.

CREATE TABLE IF NOT EXISTS public.accounts (
    id                      uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id                 uuid NOT NULL,
    agency_id               uuid NULL,
    account_number          varchar(30) NULL,
    label                   varchar(80) NOT NULL,
    currency                varchar(3) NOT NULL DEFAULT 'USD',
    available_balance_cents bigint NOT NULL DEFAULT 0,
    total_balance_cents     bigint NOT NULL DEFAULT 0,
    created_at              timestamptz NOT NULL DEFAULT now(),
    updated_at              timestamptz NOT NULL DEFAULT now(),
    deleted_at              timestamptz NULL,
    CONSTRAINT accounts_pkey PRIMARY KEY (id),
    CONSTRAINT accounts_currency_chk CHECK (char_length(currency) = 3),
    CONSTRAINT accounts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE
);

-- Idempotent guarantees for environments where accounts already existed (001_init.sql).
ALTER TABLE public.accounts ADD COLUMN IF NOT EXISTS agency_id uuid NULL;
ALTER TABLE public.accounts ADD COLUMN IF NOT EXISTS account_number varchar(30) NULL;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'accounts_agency_id_fkey') THEN
        ALTER TABLE public.accounts
            ADD CONSTRAINT accounts_agency_id_fkey
            FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE RESTRICT;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS idx_accounts_account_number_unique
    ON public.accounts USING btree (account_number) WHERE (account_number IS NOT NULL AND deleted_at IS NULL);
CREATE INDEX IF NOT EXISTS idx_accounts_agency_id
    ON public.accounts USING btree (agency_id) WHERE (deleted_at IS NULL);
CREATE INDEX IF NOT EXISTS idx_accounts_user_id
    ON public.accounts USING btree (user_id);

COMMENT ON TABLE public.accounts IS 'Bank accounts.';
COMMENT ON COLUMN public.accounts.id IS 'Primary key.';
COMMENT ON COLUMN public.accounts.agency_id IS 'FK to public.agencies(id).';
COMMENT ON COLUMN public.accounts.account_number IS 'Public bank account number.';
