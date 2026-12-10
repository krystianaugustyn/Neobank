CREATE TABLE exchange_rates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    base_currency VARCHAR(3) NOT NULL,
    quote_currency VARCHAR(3) NOT NULL,
    rate NUMERIC(19, 8) NOT NULL CHECK ( rate > 0 ),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (base_currency, quote_currency)
);

INSERT INTO exchange_rates (base_currency, quote_currency, rate)
VALUES
    ('PLN', 'EUR', 0.22),
    ('EUR', 'PLN', 4.40),
    ('PLN', 'USD', 0.25),
    ('USD', 'PLN', 3.90)

