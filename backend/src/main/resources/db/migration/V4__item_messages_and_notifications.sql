CREATE TABLE item_messages (
    message_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    sender_user_id BIGINT NOT NULL,
    message_content VARCHAR(1000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_item_messages_item FOREIGN KEY (item_id) REFERENCES items (item_id),
    CONSTRAINT fk_item_messages_sender FOREIGN KEY (sender_user_id) REFERENCES users (user_id),
    INDEX idx_item_messages_item_time (item_id, created_at),
    INDEX idx_item_messages_sender_time (sender_user_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE notifications (
    notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recipient_user_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    content VARCHAR(500) NOT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    related_item_id BIGINT NULL,
    related_claim_id BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_recipient FOREIGN KEY (recipient_user_id) REFERENCES users (user_id),
    INDEX idx_notifications_recipient_time (recipient_user_id, created_at),
    INDEX idx_notifications_read (recipient_user_id, is_read)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
