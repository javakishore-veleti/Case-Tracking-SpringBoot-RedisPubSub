CREATE TABLE customer_qual (
    qual_id VARCHAR(64) NOT NULL,
    account_number VARCHAR(32) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    vin VARCHAR(17) NOT NULL,
    qual_code VARCHAR(64) NOT NULL,
    qual_name VARCHAR(128) NOT NULL,
    qual_status VARCHAR(32) NOT NULL,
    program_code VARCHAR(64) NOT NULL,
    effective_on DATE NOT NULL,
    expires_on DATE NOT NULL,
    CONSTRAINT pk_customer_qual PRIMARY KEY (qual_id)
);

CREATE INDEX idx_customer_qual_account_channel
    ON customer_qual (account_number, channel);
