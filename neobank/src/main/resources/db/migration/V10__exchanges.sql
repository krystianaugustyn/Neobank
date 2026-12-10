CREATE TABLE exchanges (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    from_account_id UUID NOT NULL,
    to_account_id UUID NOT NULL,
    from_amount NUMERIC(19,4) NOT NULL,
    from_currency VARCHAR(3) NOT NULL,
    to_amount NUMERIC(19, 4) NOT NULL,
    to_currency VARCHAR(3) NOT NULL,
    rate NUMERIC(19, 8) NOT NULL,
    ledger_transaction_id UUID NOT NULL REFERENCES ledger_transactions(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);