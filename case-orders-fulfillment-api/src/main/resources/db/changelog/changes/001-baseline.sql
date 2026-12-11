CREATE TABLE fulfillment_baseline (
    baseline_id VARCHAR(32) NOT NULL,
    note VARCHAR(256) NOT NULL,
    CONSTRAINT pk_fulfillment_baseline PRIMARY KEY (baseline_id)
);

INSERT INTO fulfillment_baseline (baseline_id, note)
VALUES ('001', 'listener-only baseline');
