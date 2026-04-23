CREATE TABLE chat_messages (
    chat_message_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_id BIGINT NULL,
    sender_user_id BIGINT NOT NULL,
    recipient_user_id BIGINT NOT NULL,
    message_content VARCHAR(2000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_messages_item FOREIGN KEY (item_id) REFERENCES items (item_id),
    CONSTRAINT fk_chat_messages_sender FOREIGN KEY (sender_user_id) REFERENCES users (user_id),
    CONSTRAINT fk_chat_messages_recipient FOREIGN KEY (recipient_user_id) REFERENCES users (user_id),
    INDEX idx_chat_messages_pair_time (sender_user_id, recipient_user_id, created_at),
    INDEX idx_chat_messages_item_time (item_id, created_at),
    INDEX idx_chat_messages_recipient_time (recipient_user_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
