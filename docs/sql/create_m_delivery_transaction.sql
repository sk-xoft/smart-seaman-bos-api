-- MySQL 8.0. Select the BOS database before running this script.
-- Requires an InnoDB m_delivery table with a unique id.
-- Match the parent key, including integer signedness or UUID collation.
SET @delivery_id_type = (
    SELECT CONCAT(COLUMN_TYPE,
                  IF(CHARACTER_SET_NAME IS NULL, '',
                     CONCAT(' CHARACTER SET ', CHARACTER_SET_NAME, ' COLLATE ', COLLATION_NAME)))
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'm_delivery'
      AND COLUMN_NAME = 'id'
);

-- Store the carrier event time in Asia/Bangkok. Use empty strings for
-- missing location and postcode so repeated imports match the unique key.
SET @delivery_ddl = CONCAT(
'CREATE TABLE IF NOT EXISTS m_delivery_transaction (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    delivery_id ', @delivery_id_type, ' NOT NULL,
    tracking_no VARCHAR(64) NOT NULL,
    status_code VARCHAR(32) NOT NULL,
    status_description VARCHAR(500) NOT NULL,
    status_date DATETIME NOT NULL COMMENT ''Thailand Post event time (Asia/Bangkok)'',
    location VARCHAR(255) NOT NULL DEFAULT '''',
    postcode VARCHAR(16) NOT NULL DEFAULT '''',
    delivery_description TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_delivery_event (delivery_id, tracking_no, status_date, status_code, location, postcode),
    KEY idx_tracking_history (tracking_no, status_date),
    CONSTRAINT fk_delivery_transaction_delivery FOREIGN KEY (delivery_id)
        REFERENCES m_delivery (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci'
);

PREPARE create_delivery_history FROM @delivery_ddl;
EXECUTE create_delivery_history;
DEALLOCATE PREPARE create_delivery_history;
