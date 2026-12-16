-- Safe, non-destructive upgrade for an EXISTING smart_retail_db.
-- Can be run once or rerun: each change is applied only if it is missing.
-- Preserves users, products, sales and sale items.

USE smart_retail_db;

-- ---------- products.unit_type ----------
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'products'
        AND COLUMN_NAME = 'unit_type') = 0,
    'ALTER TABLE products ADD COLUMN unit_type VARCHAR(10) NOT NULL DEFAULT ''UNIT'' AFTER category',
    'SELECT ''products.unit_type already exists'' AS note'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- products.stock_quantity as DECIMAL(10,3) ----------
ALTER TABLE products
    MODIFY COLUMN stock_quantity DECIMAL(10,3) NOT NULL DEFAULT 0;

UPDATE products
SET unit_type = 'UNIT'
WHERE id > 0
  AND (unit_type IS NULL OR unit_type = '');

-- ---------- sale_items.quantity as DECIMAL(10,3) ----------
ALTER TABLE sale_items
    MODIFY COLUMN quantity DECIMAL(10,3) NOT NULL;

-- ---------- sale_items.display_quantity ----------
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'sale_items'
        AND COLUMN_NAME = 'display_quantity') = 0,
    'ALTER TABLE sale_items ADD COLUMN display_quantity DECIMAL(10,3) NULL AFTER quantity',
    'SELECT ''sale_items.display_quantity already exists'' AS note'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- sale_items.display_unit ----------
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'sale_items'
        AND COLUMN_NAME = 'display_unit') = 0,
    'ALTER TABLE sale_items ADD COLUMN display_unit VARCHAR(10) NULL AFTER display_quantity',
    'SELECT ''sale_items.display_unit already exists'' AS note'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- sale_items.returned_quantity ----------
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'sale_items'
        AND COLUMN_NAME = 'returned_quantity') = 0,
    'ALTER TABLE sale_items ADD COLUMN returned_quantity DECIMAL(10,3) NOT NULL DEFAULT 0 AFTER line_total',
    'SELECT ''sale_items.returned_quantity already exists'' AS note'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Old bills were unit-based. Fill missing display values from base quantity.
UPDATE sale_items
SET display_quantity = quantity,
    display_unit = 'UNIT'
WHERE id > 0
  AND (display_quantity IS NULL
       OR display_unit IS NULL
       OR display_unit = '');

ALTER TABLE sale_items
    MODIFY COLUMN display_quantity DECIMAL(10,3) NOT NULL,
    MODIFY COLUMN display_unit VARCHAR(10) NOT NULL DEFAULT 'UNIT';

-- ---------- indexes (safe to rerun) ----------
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'products'
        AND INDEX_NAME = 'idx_products_unit_type') = 0,
    'CREATE INDEX idx_products_unit_type ON products(unit_type)',
    'SELECT ''idx_products_unit_type already exists'' AS note'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'sale_items'
        AND INDEX_NAME = 'idx_sale_items_display_unit') = 0,
    'CREATE INDEX idx_sale_items_display_unit ON sale_items(display_unit)',
    'SELECT ''idx_sale_items_display_unit already exists'' AS note'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
