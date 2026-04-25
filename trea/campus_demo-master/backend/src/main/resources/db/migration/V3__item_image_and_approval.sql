ALTER TABLE items
    MODIFY COLUMN item_description VARCHAR(1000) NOT NULL,
    ADD COLUMN image_url VARCHAR(500) NULL AFTER item_description,
    ADD COLUMN approval_status VARCHAR(30) NOT NULL DEFAULT 'APPROVED' AFTER item_status;

CREATE INDEX idx_items_approval_status_created ON items (approval_status, created_at);
CREATE INDEX idx_items_status_approval_created ON items (item_status, approval_status, created_at);
