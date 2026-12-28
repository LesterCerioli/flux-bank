-- 003_agencies_accounts_customers.sql
-- Flux Bank - agencies, account agency/number extension, and customers.
-- Plug-and-play: additive only, no destructive changes to existing tables/data.

CREATE TABLE IF NOT EXISTS public.agencies (
    id          uuid DEFAULT gen_random_uuid() NOT NULL,
    code        varchar(20)  NOT NULL,
    name        varchar(120) NOT NULL,
    country     varchar(2)   NOT NULL DEFAULT 'US',
    city        varchar(120) NULL,
    status      varchar(20)  NOT NULL DEFAULT 'active',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    deleted_at  timestamptz  NULL,
    CONSTRAINT agencies_pkey PRIMARY KEY (id),
    CONSTRAINT agencies_status_chk CHECK (status IN ('active', 'inactive', 'closed'))
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_agencies_code_unique
    ON public.agencies USING btree (code) WHERE (deleted_at IS NULL);
CREATE INDEX IF NOT EXISTS idx_agencies_status
    ON public.agencies USING btree (status) WHERE (deleted_at IS NULL);

COMMENT ON TABLE public.agencies IS 'Bank branches/agencies.';
COMMENT ON COLUMN public.agencies.code IS 'Public agency identifier (branch number).';

-- Extend existing public.accounts (keeps existing columns/data; plug-and-play).
ALTER TABLE public.accounts
    ADD COLUMN IF NOT EXISTS agency_id uuid NULL,
    ADD COLUMN IF NOT EXISTS account_number varchar(30) NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'accounts_agency_id_fkey'
    ) THEN
        ALTER TABLE public.accounts
            ADD CONSTRAINT accounts_agency_id_fkey
            FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE RESTRICT;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS idx_accounts_account_number_unique
    ON public.accounts USING btree (account_number) WHERE (account_number IS NOT NULL AND deleted_at IS NULL);
CREATE INDEX IF NOT EXISTS idx_accounts_agency_id
    ON public.accounts USING btree (agency_id) WHERE (deleted_at IS NULL);

COMMENT ON COLUMN public.accounts.agency_id IS 'FK to public.agencies(id).';
COMMENT ON COLUMN public.accounts.account_number IS 'Public bank account number.';


CREATE TABLE IF NOT EXISTS public.customers (
    id          uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id     uuid NOT NULL,
    account_id  uuid NOT NULL,
    agency_id   uuid NOT NULL,
    status      varchar(20)  NOT NULL DEFAULT 'active',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    deleted_at  timestamptz  NULL,
    CONSTRAINT customers_pkey PRIMARY KEY (id),
    CONSTRAINT customers_status_chk CHECK (status IN ('active', 'blocked', 'pending', 'closed')),
    CONSTRAINT customers_user_id_fkey FOREIGN KEY (user_id)
        REFERENCES public.users(id) ON DELETE RESTRICT,
    CONSTRAINT customers_account_id_fkey FOREIGN KEY (account_id)
        REFERENCES public.accounts(id) ON DELETE RESTRICT,
    CONSTRAINT customers_agency_id_fkey FOREIGN KEY (agency_id)
        REFERENCES public.agencies(id) ON DELETE RESTRICT
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_customers_user_id_unique
    ON public.customers USING btree (user_id) WHERE (deleted_at IS NULL);
CREATE UNIQUE INDEX IF NOT EXISTS idx_customers_account_id_unique
    ON public.customers USING btree (account_id) WHERE (deleted_at IS NULL);
CREATE INDEX IF NOT EXISTS idx_customers_agency_id
    ON public.customers USING btree (agency_id) WHERE (deleted_at IS NULL);

COMMENT ON TABLE public.customers IS 'Links a user to a bank account and agency.';
COMMENT ON COLUMN public.customers.user_id IS 'Owner user (public.users.id).';
COMMENT ON COLUMN public.customers.account_id IS 'Bank account (public.accounts.id).';
COMMENT ON COLUMN public.customers.agency_id IS 'Agency/branch (public.agencies.id).';
