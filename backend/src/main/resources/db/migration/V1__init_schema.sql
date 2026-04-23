CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_no VARCHAR(32) NOT NULL UNIQUE,
    full_name VARCHAR(64) NOT NULL,
    email VARCHAR(128) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE items (
    item_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    donor_id BIGINT NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    category VARCHAR(50) NOT NULL,
    item_description VARCHAR(500) NOT NULL,
    pickup_location VARCHAR(120) NOT NULL,
    item_status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_donor FOREIGN KEY (donor_id) REFERENCES users (user_id),
    INDEX idx_items_status_created (item_status, created_at),
    INDEX idx_items_donor_created (donor_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE claims (
    claim_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    requester_id BIGINT NOT NULL,
    request_note VARCHAR(300),
    claim_status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_item FOREIGN KEY (item_id) REFERENCES items (item_id),
    CONSTRAINT fk_claims_requester FOREIGN KEY (requester_id) REFERENCES users (user_id),
    INDEX idx_claims_requester_created (requester_id, created_at),
    INDEX idx_claims_owner_lookup (item_id, claim_status, created_at),
    INDEX idx_claims_item_requester_status (item_id, requester_id, claim_status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
