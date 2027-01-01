ALTER TABLE stores
    ADD COLUMN plan_expires_at TIMESTAMPTZ;

CREATE INDEX idx_stores_plan_expires
    ON stores (plan, plan_expires_at);
