USE mall_system;

-- Supplementary indexes for common query paths not fully covered in 01_schema.sql.
-- Existing indexes and unique keys defined in the original schema are intentionally not recreated.

CREATE INDEX idx_address_user_default ON user_addresses (user_id, is_default);

CREATE INDEX idx_category_parent_status ON categories (parent_id, status);

CREATE INDEX idx_products_status_category_brand ON products (status, category_id, brand_id);

CREATE INDEX idx_skus_product_status_stock ON product_skus (product_id, status, stock);

CREATE INDEX idx_cart_user_selected ON cart_items (user_id, selected);

CREATE INDEX idx_orders_user_created ON orders (user_id, created_at);

CREATE INDEX idx_user_coupon_user_status ON user_coupons (user_id, status);

CREATE INDEX idx_operation_module_created ON operation_logs (module_name, created_at);
