CREATE TABLE fraud_transfer_log (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_fraud_transfer_log_on_userId_createdAt ON fraud_transfer_log (user_id, created_at);