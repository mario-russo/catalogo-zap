CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE users (
    id            UUID PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(180) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE stores (
    id                 UUID PRIMARY KEY,
    owner_id           UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name               VARCHAR(100) NOT NULL,
    slug               VARCHAR(60)  NOT NULL,
    whatsapp           VARCHAR(20)  NOT NULL,
    description        VARCHAR(400),
    logo_url           VARCHAR(500),
    primary_color      VARCHAR(7)   NOT NULL DEFAULT '#059669',
    delivery_fee_cents BIGINT       NOT NULL DEFAULT 0 CHECK (delivery_fee_cents >= 0),
    pix_key            VARCHAR(140),
    is_open            BOOLEAN      NOT NULL DEFAULT TRUE,
    plan               VARCHAR(20)  NOT NULL DEFAULT 'FREE',
    order_seq          BIGINT       NOT NULL DEFAULT 1000,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_stores_slug UNIQUE (slug),
    CONSTRAINT uk_stores_owner UNIQUE (owner_id)
);

CREATE TABLE categories (
    id         UUID PRIMARY KEY,
    store_id   UUID        NOT NULL REFERENCES stores (id) ON DELETE CASCADE,
    name       VARCHAR(80) NOT NULL,
    sort_order INT         NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_categories_store_sort
    ON categories (store_id, sort_order, name);

CREATE TABLE products (
    id           UUID PRIMARY KEY,
    store_id     UUID         NOT NULL REFERENCES stores (id) ON DELETE CASCADE,
    category_id  UUID REFERENCES categories (id) ON DELETE SET NULL,
    name         VARCHAR(120) NOT NULL,
    description  VARCHAR(600),
    price_cents  BIGINT       NOT NULL CHECK (price_cents >= 0),
    image_url    VARCHAR(500),
    is_available BOOLEAN      NOT NULL DEFAULT TRUE,
    sort_order   INT          NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Indexed pagination and category filtering for admin
CREATE INDEX idx_products_store_cat_sort
    ON products (store_id, category_id, sort_order, name);

-- Partial index optimized for public storefront queries (available products only)
CREATE INDEX idx_products_store_available
    ON products (store_id, category_id, sort_order, name)
    WHERE is_available = TRUE;

-- Trigram GIN index for fast case-insensitive substring search (ILIKE '%term%')
CREATE INDEX idx_products_name_trgm
    ON products USING GIN (name gin_trgm_ops);

CREATE TABLE orders (
    id                 UUID PRIMARY KEY,
    store_id           UUID         NOT NULL REFERENCES stores (id) ON DELETE CASCADE,
    code               BIGINT       NOT NULL,
    customer_name      VARCHAR(120) NOT NULL,
    customer_phone     VARCHAR(20),
    delivery_type      VARCHAR(20)  NOT NULL,
    address            VARCHAR(300),
    payment_method     VARCHAR(20)  NOT NULL,
    change_for_cents   BIGINT,
    notes              VARCHAR(400),
    subtotal_cents     BIGINT       NOT NULL CHECK (subtotal_cents >= 0),
    delivery_fee_cents BIGINT       NOT NULL CHECK (delivery_fee_cents >= 0),
    total_cents        BIGINT       NOT NULL CHECK (total_cents >= 0),
    status             VARCHAR(20)  NOT NULL DEFAULT 'NEW',
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_orders_store_code UNIQUE (store_id, code)
);

-- Paginated orders ordered by newest first & dashboard date aggregations
CREATE INDEX idx_orders_store_created
    ON orders (store_id, created_at DESC);

-- Filtered paginated orders by status
CREATE INDEX idx_orders_store_status_created
    ON orders (store_id, status, created_at DESC);

CREATE TABLE order_items (
    id               UUID PRIMARY KEY,
    order_id         UUID         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id       UUID REFERENCES products (id) ON DELETE SET NULL,
    product_name     VARCHAR(120) NOT NULL,
    unit_price_cents BIGINT       NOT NULL CHECK (unit_price_cents >= 0),
    quantity         INT          NOT NULL CHECK (quantity >= 1),
    notes            VARCHAR(200)
);

CREATE INDEX idx_order_items_order_id
    ON order_items (order_id);
