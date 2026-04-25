CREATE TABLE IF NOT EXISTS item_categories (
    category_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_item_categories_name UNIQUE (category_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

INSERT INTO item_categories (category_name)
SELECT DISTINCT i.category
FROM items i
WHERE i.category IS NOT NULL
  AND TRIM(i.category) <> ''
  AND NOT EXISTS (
      SELECT 1 FROM item_categories c WHERE c.category_name = i.category
  );

INSERT INTO item_categories (category_name)
SELECT '学习用品'
WHERE NOT EXISTS (SELECT 1 FROM item_categories WHERE category_name = '学习用品');

INSERT INTO item_categories (category_name)
SELECT '生活用品'
WHERE NOT EXISTS (SELECT 1 FROM item_categories WHERE category_name = '生活用品');

INSERT INTO item_categories (category_name)
SELECT '电子产品'
WHERE NOT EXISTS (SELECT 1 FROM item_categories WHERE category_name = '电子产品');

INSERT INTO item_categories (category_name)
SELECT '运动器材'
WHERE NOT EXISTS (SELECT 1 FROM item_categories WHERE category_name = '运动器材');
