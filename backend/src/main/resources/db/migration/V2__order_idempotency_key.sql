ALTER TABLE orders
    ADD COLUMN idempotency_key VARCHAR(64);

CREATE UNIQUE INDEX uk_orders_store_idempotency
    ON orders (store_id, idempotency_key)
    WHERE idempotency_key IS NOT NULL;
