ALTER TABLE accounts
    ADD COLUMN type VARCHAR(20) NOT NULL DEFAULT 'USER';

ALTER TABLE accounts
    ALTER COLUMN user_id DROP NOT NULL;

ALTER TABLE accounts
    DROP CONSTRAINT accounts_balance_check;

ALTER TABLE accounts
    ADD CONSTRAINT accounts_balance_check
        CHECK (type = 'SYSTEM' OR balance >= 0);

ALTER TABLE accounts
    ADD CONSTRAINT accounts_type_user_check
        CHECK (
            (type = 'USER' AND user_id IS NOT NULL)
                OR (type = 'SYSTEM' AND user_id IS NULL)
            );

CREATE UNIQUE INDEX uq_accounts_system_currency
    ON accounts (currency) WHERE type = 'SYSTEM';

INSERT INTO accounts (id, user_id, currency, balance, type)
VALUES ('00000000-0000-0000-0000-000000000001', NULL, 'PLN', 0, 'SYSTEM');

INSERT INTO accounts (id, user_id, currency, balance, type)
VALUES ('00000000-0000-0000-0000-000000000002', NULL, 'EUR', 0, 'SYSTEM');