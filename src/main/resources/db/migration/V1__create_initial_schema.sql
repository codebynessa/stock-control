-- V1: schema inicial do Stock Control (categories, products, stock_movements)

CREATE TABLE categories (
    id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name   VARCHAR(100) NOT NULL UNIQUE,
    active BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE products (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku           VARCHAR(50)  NOT NULL UNIQUE,
    name          VARCHAR(150) NOT NULL,
    category_id   BIGINT       NOT NULL REFERENCES categories (id),
    minimum_stock INTEGER      NOT NULL DEFAULT 0 CHECK (minimum_stock >= 0),
    balance       INTEGER      NOT NULL DEFAULT 0 CHECK (balance >= 0),
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_products_category_id ON products (category_id);

CREATE TABLE stock_movements (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id  BIGINT       NOT NULL REFERENCES products (id) ON DELETE RESTRICT,
    type        VARCHAR(10)  NOT NULL CHECK (type IN ('ENTRY', 'EXIT')),
    quantity    INTEGER      NOT NULL CHECK (quantity > 0),
    reason      VARCHAR(255) NOT NULL CHECK (length(btrim(reason)) > 0),
    occurred_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_stock_movements_product_occurred
    ON stock_movements (product_id, occurred_at DESC);