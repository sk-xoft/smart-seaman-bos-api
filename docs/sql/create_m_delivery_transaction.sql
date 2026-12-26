CREATE TABLE IF NOT EXISTS m_delivery_transaction (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    delivery_id CHAR(36) NOT NULL,
    tracking_no VARCHAR(64) NOT NULL,
    status_code VARCHAR(32) NOT NULL,
    status_description VARCHAR(500) NOT NULL,
    status_date DATETIME NOT NULL COMMENT 'Thailand Post event time (Asia/Bangkok)',
    location VARCHAR(255) NOT NULL DEFAULT '',
    postcode VARCHAR(16) NOT NULL DEFAULT '',
    delivery_description TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_delivery_event (delivery_id, tracking_no, status_date, status_code, location, postcode),
    KEY idx_tracking_history (tracking_no, status_date),
    CONSTRAINT fk_delivery_transaction_delivery FOREIGN KEY (delivery_id)
        REFERENCES m_delivery (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
