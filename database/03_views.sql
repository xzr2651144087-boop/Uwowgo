USE mall_system;

DROP VIEW IF EXISTS v_product_display;
CREATE VIEW v_product_display AS
SELECT
    p.id,
    p.product_no,
    p.product_name,
    c.category_name,
    b.brand_name,
    p.main_image,
    p.status,
    COALESCE(MIN(s.price), 0.00) AS min_price,
    COALESCE(MAX(s.price), 0.00) AS max_price,
    COALESCE(SUM(s.stock), 0) AS total_stock,
    p.sales_count
FROM products p
LEFT JOIN categories c ON c.id = p.category_id
LEFT JOIN brands b ON b.id = p.brand_id
LEFT JOIN product_skus s ON s.product_id = p.id
GROUP BY
    p.id,
    p.product_no,
    p.product_name,
    c.category_name,
    b.brand_name,
    p.main_image,
    p.status,
    p.sales_count;

DROP VIEW IF EXISTS v_cart_detail;
CREATE VIEW v_cart_detail AS
SELECT
    ci.id,
    ci.user_id,
    u.username,
    ci.product_id,
    p.product_name,
    ci.sku_id,
    s.sku_name,
    s.price,
    ci.quantity,
    s.stock,
    ci.selected,
    ROUND(ci.quantity * s.price, 2) AS subtotal_amount
FROM cart_items ci
JOIN users u ON u.id = ci.user_id
JOIN products p ON p.id = ci.product_id
JOIN product_skus s ON s.id = ci.sku_id;

DROP VIEW IF EXISTS v_order_summary;
CREATE VIEW v_order_summary AS
SELECT
    o.id,
    o.order_no,
    u.username,
    u.nickname,
    o.total_amount,
    o.discount_amount,
    o.freight_amount,
    o.pay_amount,
    o.order_status,
    o.payment_status,
    o.created_at,
    COUNT(DISTINCT oi.product_id) AS product_kind_count
FROM orders o
JOIN users u ON u.id = o.user_id
LEFT JOIN order_items oi ON oi.order_id = o.id
GROUP BY
    o.id,
    o.order_no,
    u.username,
    u.nickname,
    o.total_amount,
    o.discount_amount,
    o.freight_amount,
    o.pay_amount,
    o.order_status,
    o.payment_status,
    o.created_at;
