CREATE TABLE customer_order (
    order_id VARCHAR(64) NOT NULL,
    order_number VARCHAR(64) NOT NULL,
    account_number VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    vin VARCHAR(17) NOT NULL,
    order_type VARCHAR(32) NOT NULL,
    order_status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT pk_customer_order PRIMARY KEY (order_id),
    CONSTRAINT uq_customer_order_number UNIQUE (order_number)
);

CREATE INDEX idx_customer_order_account
    ON customer_order (account_number);
