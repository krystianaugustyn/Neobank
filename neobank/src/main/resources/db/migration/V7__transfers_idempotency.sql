ALTER TABLE transfers ADD COLUMN user_id UUID;

ALTER TABLE transfers ADD COLUMN idempotency_key VARCHAR(100);

CREATE UNIQUE INDEX uq_transfers_user_idempotency ON transfers(user_id, idempotency_key);