-- =========================================================
-- 电商平台系统管理数据库设计
-- 数据库：mall_system
-- 说明：包含用户、商品、购物车、订单、支付、库存、评价、优惠券、售后、客服等 22 张表
-- 适用：MySQL 8.x
-- =========================================================

DROP DATABASE IF EXISTS mall_system;
CREATE DATABASE mall_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE mall_system;

-- =========================================================
-- 反向删除旧表，避免外键依赖导致删除失败
-- =========================================================
DROP TABLE IF EXISTS operation_logs;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS support_messages;
DROP TABLE IF EXISTS support_tickets;
DROP TABLE IF EXISTS after_sales;
DROP TABLE IF EXISTS user_coupons;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS product_reviews;
DROP TABLE IF EXISTS browsing_history;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS inventory_logs;
DROP TABLE IF EXISTS shipment_traces;
DROP TABLE IF EXISTS shipments;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_status_logs;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS product_skus;
DROP TABLE IF EXISTS product_specs;
DROP TABLE IF EXISTS product_images;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS brands;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS user_addresses;
DROP TABLE IF EXISTS users;

-- =========================================================
-- 1. 用户表
-- =========================================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码，课程实验中可简化为明文存储',
    nickname VARCHAR(50) COMMENT '用户昵称',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' COMMENT '角色：ADMIN-管理员，CUSTOMER-普通用户',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常，0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_phone (phone),
    KEY idx_users_role (role),
    KEY idx_users_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =========================================================
-- 2. 用户收货地址表
-- =========================================================
CREATE TABLE user_addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver_name VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    receiver_phone VARCHAR(20) NOT NULL COMMENT '收货人电话',
    province VARCHAR(50) NOT NULL COMMENT '省份',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认地址：1是，0否',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    KEY idx_address_user (user_id),
    CONSTRAINT fk_address_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收货地址表';

-- =========================================================
-- 3. 商品分类表
-- 支持一级分类和二级分类
-- =========================================================
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT NULL COMMENT '父分类ID，NULL表示一级分类',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    KEY idx_category_parent (parent_id),
    KEY idx_category_status (status),
    CONSTRAINT fk_category_parent
        FOREIGN KEY (parent_id) REFERENCES categories(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- =========================================================
-- 4. 品牌表
-- =========================================================
CREATE TABLE brands (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '品牌ID',
    brand_name VARCHAR(100) NOT NULL COMMENT '品牌名称',
    logo_url VARCHAR(255) COMMENT '品牌Logo地址',
    description VARCHAR(255) COMMENT '品牌介绍',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_brands_name (brand_name),
    KEY idx_brands_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品品牌表';

-- =========================================================
-- 5. 商品表 SPU
-- 表示一个商品整体，例如 iPhone 15
-- =========================================================
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    product_no VARCHAR(50) NOT NULL COMMENT '商品编号',
    product_name VARCHAR(150) NOT NULL COMMENT '商品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    brand_id BIGINT DEFAULT NULL COMMENT '品牌ID',
    main_image VARCHAR(255) COMMENT '商品主图',
    description TEXT COMMENT '商品详情描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '商品状态：1上架，0下架',
    sales_count INT NOT NULL DEFAULT 0 COMMENT '销量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_products_no (product_no),
    KEY idx_products_name (product_name),
    KEY idx_products_category (category_id),
    KEY idx_products_brand (brand_id),
    KEY idx_products_status (status),

    CONSTRAINT fk_product_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_product_brand
        FOREIGN KEY (brand_id) REFERENCES brands(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表SPU';

-- =========================================================
-- 6. 商品图片表
-- 一个商品可以对应多张图片
-- =========================================================
CREATE TABLE product_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品图片ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    image_url VARCHAR(255) NOT NULL COMMENT '图片地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    is_main TINYINT NOT NULL DEFAULT 0 COMMENT '是否主图：1是，0否',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_product_images_product (product_id),
    CONSTRAINT fk_product_image_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

-- =========================================================
-- 7. 商品规格属性表
-- 例如颜色、内存、尺寸等
-- =========================================================
CREATE TABLE product_specs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品规格ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    spec_name VARCHAR(50) NOT NULL COMMENT '规格名称，如颜色、内存',
    spec_value VARCHAR(100) NOT NULL COMMENT '规格值，如黑色、256GB',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_product_specs_product (product_id),
    CONSTRAINT fk_product_spec_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格属性表';

-- =========================================================
-- 8. 商品SKU表
-- 表示具体可购买规格，例如 黑色/256GB
-- =========================================================
CREATE TABLE product_skus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'SKU ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_no VARCHAR(50) NOT NULL COMMENT 'SKU编号',
    sku_name VARCHAR(150) NOT NULL COMMENT 'SKU名称',
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '销售价格',
    original_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '原价',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    spec_data VARCHAR(255) COMMENT '规格组合，例如颜色:黑色;内存:256GB',
    status TINYINT NOT NULL DEFAULT 1 COMMENT 'SKU状态：1启用，0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_sku_no (sku_no),
    KEY idx_skus_product (product_id),
    KEY idx_skus_status (status),

    CONSTRAINT fk_sku_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU表';

-- =========================================================
-- 9. 购物车表
-- 一个用户的购物车中可以包含多个SKU
-- =========================================================
CREATE TABLE cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车项ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '购买数量',
    selected TINYINT NOT NULL DEFAULT 1 COMMENT '是否选中：1选中，0未选中',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_cart_user_sku (user_id, sku_id),
    KEY idx_cart_user (user_id),
    KEY idx_cart_product (product_id),
    KEY idx_cart_sku (sku_id),

    CONSTRAINT fk_cart_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_cart_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_cart_sku
        FOREIGN KEY (sku_id) REFERENCES product_skus(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- =========================================================
-- 10. 订单主表
-- 记录订单整体信息
-- =========================================================
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '下单用户ID',
    address_id BIGINT DEFAULT NULL COMMENT '收货地址ID',
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品总金额',
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    freight_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费金额',
    pay_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    order_status VARCHAR(30) NOT NULL DEFAULT 'CREATED' COMMENT '订单状态：CREATED待支付，PAID待发货，SHIPPED待收货，RECEIVED已签收，COMPLETED已完成，CANCELLED已取消',
    payment_status VARCHAR(30) NOT NULL DEFAULT 'UNPAID' COMMENT '支付状态：UNPAID未支付，PAID已支付，REFUNDED已退款',
    remark VARCHAR(255) COMMENT '买家备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    paid_at DATETIME DEFAULT NULL COMMENT '支付时间',
    shipped_at DATETIME DEFAULT NULL COMMENT '发货时间',
    received_at DATETIME DEFAULT NULL COMMENT '签收时间',
    completed_at DATETIME DEFAULT NULL COMMENT '完成时间',
    cancelled_at DATETIME DEFAULT NULL COMMENT '取消时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_orders_order_no (order_no),
    KEY idx_orders_user (user_id),
    KEY idx_orders_status (order_status),
    KEY idx_orders_payment_status (payment_status),
    KEY idx_orders_created_at (created_at),

    CONSTRAINT fk_order_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_order_address
        FOREIGN KEY (address_id) REFERENCES user_addresses(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- =========================================================
-- 11. 订单明细表
-- 记录订单中每个商品SKU的购买信息
-- 注意：保存商品快照，避免商品改价改名影响历史订单
-- =========================================================
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    product_name VARCHAR(150) NOT NULL COMMENT '商品名称快照',
    sku_name VARCHAR(150) NOT NULL COMMENT 'SKU名称快照',
    product_image VARCHAR(255) COMMENT '商品图片快照',
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '下单单价',
    quantity INT NOT NULL DEFAULT 1 COMMENT '购买数量',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '小计金额',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_order_items_order (order_id),
    KEY idx_order_items_product (product_id),
    KEY idx_order_items_sku (sku_id),

    CONSTRAINT fk_order_item_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_order_item_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_order_item_sku
        FOREIGN KEY (sku_id) REFERENCES product_skus(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- =========================================================
-- 12. 订单状态日志表
-- 记录订单状态变化过程
-- =========================================================
CREATE TABLE order_status_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单状态日志ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    old_status VARCHAR(30) COMMENT '原订单状态',
    new_status VARCHAR(30) NOT NULL COMMENT '新订单状态',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
    operator_type VARCHAR(20) NOT NULL DEFAULT 'SYSTEM' COMMENT '操作人类型：USER，ADMIN，SYSTEM',
    remark VARCHAR(255) COMMENT '状态变更说明',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_order_status_order (order_id),
    KEY idx_order_status_created (created_at),

    CONSTRAINT fk_order_status_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_order_status_operator
        FOREIGN KEY (operator_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单状态日志表';

CREATE TABLE shipments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物流单ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    logistics_company VARCHAR(100) NOT NULL COMMENT '物流公司',
    tracking_no VARCHAR(80) NOT NULL COMMENT '运单号',
    ship_status VARCHAR(30) NOT NULL DEFAULT 'IN_TRANSIT' COMMENT '物流状态',
    shipped_at DATETIME DEFAULT NULL COMMENT '发货时间',
    signed_at DATETIME DEFAULT NULL COMMENT '签收时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_shipment_order (order_id),
    UNIQUE KEY uk_shipment_tracking_no (tracking_no),
    KEY idx_shipment_status (ship_status),

    CONSTRAINT fk_shipment_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流单表';

CREATE TABLE shipment_traces (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物流轨迹ID',
    shipment_id BIGINT NOT NULL COMMENT '物流单ID',
    trace_status VARCHAR(30) NOT NULL COMMENT '轨迹状态',
    content VARCHAR(255) NOT NULL COMMENT '轨迹内容',
    trace_time DATETIME NOT NULL COMMENT '轨迹时间',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_shipment_trace_shipment (shipment_id),
    KEY idx_shipment_trace_time (trace_time),

    CONSTRAINT fk_shipment_trace_shipment
        FOREIGN KEY (shipment_id) REFERENCES shipments(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流轨迹表';

-- =========================================================
-- 13. 支付记录表
-- 课程实验中可以模拟支付
-- =========================================================
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支付记录ID',
    payment_no VARCHAR(50) NOT NULL COMMENT '支付流水号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    pay_method VARCHAR(30) NOT NULL DEFAULT 'ALIPAY' COMMENT '支付方式：ALIPAY，WECHAT，BANK_CARD，BALANCE',
    pay_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
    pay_status VARCHAR(30) NOT NULL DEFAULT 'UNPAID' COMMENT '支付状态：UNPAID未支付，PAID已支付，FAILED支付失败，REFUNDED已退款',
    paid_at DATETIME DEFAULT NULL COMMENT '支付成功时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_payment_no (payment_no),
    UNIQUE KEY uk_payment_order (order_id),
    KEY idx_payment_user (user_id),
    KEY idx_payment_status (pay_status),

    CONSTRAINT fk_payment_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_payment_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- =========================================================
-- 14. 库存变动记录表
-- 下单扣库存、取消订单回滚库存、补货入库都记录在这里
-- =========================================================
CREATE TABLE inventory_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存日志ID',
    sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    change_type VARCHAR(30) NOT NULL COMMENT '变动类型：INIT初始化，ADD入库，ORDER_DEDUCT下单扣减，CANCEL_BACK取消回滚，REFUND_BACK退款回滚',
    change_quantity INT NOT NULL COMMENT '库存变化数量，扣减可用负数表示',
    before_stock INT NOT NULL COMMENT '变动前库存',
    after_stock INT NOT NULL COMMENT '变动后库存',
    related_order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_inventory_sku (sku_id),
    KEY idx_inventory_order (related_order_id),
    KEY idx_inventory_type (change_type),
    KEY idx_inventory_created (created_at),

    CONSTRAINT fk_inventory_sku
        FOREIGN KEY (sku_id) REFERENCES product_skus(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_inventory_order
        FOREIGN KEY (related_order_id) REFERENCES orders(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动记录表';

-- =========================================================
-- 15. 商品收藏表
-- =========================================================
CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',

    UNIQUE KEY uk_favorite_user_product (user_id, product_id),
    KEY idx_favorite_user (user_id),
    KEY idx_favorite_product (product_id),

    CONSTRAINT fk_favorite_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_favorite_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

CREATE TABLE browsing_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '浏览记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    view_count INT NOT NULL DEFAULT 1 COMMENT '浏览次数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次浏览时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后浏览时间',

    UNIQUE KEY uk_browsing_user_product (user_id, product_id),
    KEY idx_browsing_user (user_id),
    KEY idx_browsing_updated_at (updated_at),

    CONSTRAINT fk_browsing_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_browsing_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览记录表';

-- =========================================================
-- 16. 商品评价表
-- 一般评价应基于订单明细产生
-- =========================================================
CREATE TABLE product_reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    order_item_id BIGINT DEFAULT NULL COMMENT '订单明细ID',
    rating INT NOT NULL DEFAULT 5 COMMENT '评分：1-5分',
    content VARCHAR(500) COMMENT '评价内容',
    image_urls VARCHAR(1000) COMMENT '评价图片，多张图片可用逗号分隔',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1显示，0隐藏',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    KEY idx_review_user (user_id),
    KEY idx_review_product (product_id),
    KEY idx_review_order_item (order_item_id),
    KEY idx_review_rating (rating),

    CONSTRAINT fk_review_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_review_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_review_order_item
        FOREIGN KEY (order_item_id) REFERENCES order_items(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- =========================================================
-- 17. 优惠券表
-- =========================================================
CREATE TABLE coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '优惠券ID',
    coupon_name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    coupon_type VARCHAR(30) NOT NULL DEFAULT 'AMOUNT' COMMENT '优惠券类型：AMOUNT满减券，DISCOUNT折扣券',
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    discount_rate DECIMAL(5,2) DEFAULT NULL COMMENT '折扣比例，例如8.50表示八五折',
    min_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛金额',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    total_count INT NOT NULL DEFAULT 0 COMMENT '发行总数量',
    received_count INT NOT NULL DEFAULT 0 COMMENT '已领取数量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    KEY idx_coupon_time (start_time, end_time),
    KEY idx_coupon_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- =========================================================
-- 18. 用户优惠券表
-- =========================================================
CREATE TABLE user_coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户优惠券ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    status VARCHAR(30) NOT NULL DEFAULT 'UNUSED' COMMENT '状态：UNUSED未使用，USED已使用，EXPIRED已过期',
    received_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    used_at DATETIME DEFAULT NULL COMMENT '使用时间',
    order_id BIGINT DEFAULT NULL COMMENT '使用该优惠券的订单ID',

    KEY idx_user_coupon_user (user_id),
    KEY idx_user_coupon_coupon (coupon_id),
    KEY idx_user_coupon_status (status),
    KEY idx_user_coupon_order (order_id),

    CONSTRAINT fk_user_coupon_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_user_coupon_coupon
        FOREIGN KEY (coupon_id) REFERENCES coupons(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_user_coupon_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- =========================================================
-- 19. 售后申请表
-- 包括退款、退货退款等
-- =========================================================
CREATE TABLE after_sales (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '售后ID',
    after_sale_no VARCHAR(50) NOT NULL COMMENT '售后单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_item_id BIGINT DEFAULT NULL COMMENT '订单明细ID',
    user_id BIGINT NOT NULL COMMENT '申请用户ID',
    service_type VARCHAR(30) NOT NULL DEFAULT 'REFUND' COMMENT '售后类型：REFUND仅退款，RETURN_REFUND退货退款，EXCHANGE换货',
    reason VARCHAR(255) NOT NULL COMMENT '售后原因',
    refund_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
    status VARCHAR(30) NOT NULL DEFAULT 'APPLYING' COMMENT '状态：APPLYING申请中，APPROVED已同意，REJECTED已拒绝，COMPLETED已完成',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    handled_at DATETIME DEFAULT NULL COMMENT '处理时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_after_sale_no (after_sale_no),
    KEY idx_after_sale_order (order_id),
    KEY idx_after_sale_order_item (order_item_id),
    KEY idx_after_sale_user (user_id),
    KEY idx_after_sale_status (status),

    CONSTRAINT fk_after_sale_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_after_sale_order_item
        FOREIGN KEY (order_item_id) REFERENCES order_items(id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_after_sale_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后申请表';

-- =========================================================
-- 20. 客服工单表
-- =========================================================
CREATE TABLE support_tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '工单ID',
    ticket_no VARCHAR(50) NOT NULL COMMENT '工单编号',
    user_id BIGINT NOT NULL COMMENT '咨询用户ID',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    subject VARCHAR(120) NOT NULL COMMENT '工单主题',
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN' COMMENT '状态：OPEN待处理，PROCESSING处理中，CLOSED已关闭',
    last_message_at DATETIME DEFAULT NULL COMMENT '最后消息时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_support_ticket_no (ticket_no),
    KEY idx_support_ticket_user (user_id),
    KEY idx_support_ticket_order (order_id),
    KEY idx_support_ticket_status (status),

    CONSTRAINT fk_support_ticket_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_support_ticket_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服工单表';

-- =========================================================
-- 21. 客服消息表
-- =========================================================
CREATE TABLE support_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    ticket_id BIGINT NOT NULL COMMENT '工单ID',
    sender_id BIGINT NOT NULL COMMENT '发送人ID',
    sender_role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' COMMENT '发送人角色：CUSTOMER用户，ADMIN客服',
    content VARCHAR(1000) NOT NULL COMMENT '消息内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',

    KEY idx_support_message_ticket (ticket_id),
    KEY idx_support_message_sender (sender_id),

    CONSTRAINT fk_support_message_ticket
        FOREIGN KEY (ticket_id) REFERENCES support_tickets(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_support_message_sender
        FOREIGN KEY (sender_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服消息表';

CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(120) NOT NULL COMMENT '消息标题',
    content VARCHAR(500) NOT NULL COMMENT '消息内容',
    biz_type VARCHAR(30) COMMENT '业务类型',
    biz_id BIGINT DEFAULT NULL COMMENT '业务ID',
    read_status TINYINT NOT NULL DEFAULT 0 COMMENT '已读状态',
    read_at DATETIME DEFAULT NULL COMMENT '已读时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_notification_user (user_id),
    KEY idx_notification_read_status (read_status),
    KEY idx_notification_created_at (created_at),

    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';

-- =========================================================
-- 22. 系统操作日志表
-- 记录管理员或用户的关键操作
-- =========================================================
CREATE TABLE operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '操作日志ID',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
    operator_role VARCHAR(20) COMMENT '操作人角色：ADMIN，CUSTOMER，SYSTEM',
    module_name VARCHAR(50) NOT NULL COMMENT '操作模块，如商品管理、订单管理、用户管理',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型，如新增、修改、删除、下单、支付',
    description VARCHAR(255) COMMENT '操作描述',
    request_ip VARCHAR(50) COMMENT '请求IP',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',

    KEY idx_operation_operator (operator_id),
    KEY idx_operation_module (module_name),
    KEY idx_operation_type (operation_type),
    KEY idx_operation_created (created_at),

    CONSTRAINT fk_operation_user
        FOREIGN KEY (operator_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- =========================================================
-- 建表完成后可查看所有表
-- =========================================================
CREATE TABLE shops (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '店铺ID',
    shop_name VARCHAR(100) NOT NULL COMMENT '店铺名称',
    shop_logo VARCHAR(255) COMMENT '店铺Logo',
    slogan VARCHAR(120) COMMENT '店铺标语',
    description VARCHAR(255) COMMENT '店铺简介',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_shop_name (shop_name),
    KEY idx_shop_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺表';

CREATE TABLE merchant_users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '店铺成员ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_in_shop VARCHAR(30) NOT NULL DEFAULT 'OWNER' COMMENT '店铺角色',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    UNIQUE KEY uk_shop_user (shop_id, user_id),
    KEY idx_merchant_user_shop (shop_id),
    KEY idx_merchant_user_user (user_id),

    CONSTRAINT fk_merchant_user_shop
        FOREIGN KEY (shop_id) REFERENCES shops(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_merchant_user_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺成员表';

CREATE TABLE shop_follows (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关注ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',

    UNIQUE KEY uk_shop_follow (shop_id, user_id),
    KEY idx_shop_follow_shop (shop_id),
    KEY idx_shop_follow_user (user_id),

    CONSTRAINT fk_shop_follow_shop
        FOREIGN KEY (shop_id) REFERENCES shops(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_shop_follow_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺关注表';

CREATE TABLE review_append (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '追评ID',
    review_id BIGINT NOT NULL COMMENT '评价ID',
    content VARCHAR(500) COMMENT '追评内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_review_append_review (review_id),
    KEY idx_review_append_review (review_id),

    CONSTRAINT fk_review_append_review
        FOREIGN KEY (review_id) REFERENCES product_reviews(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价追评表';

CREATE TABLE review_reply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '回复ID',
    review_id BIGINT NOT NULL COMMENT '评价ID',
    replier_id BIGINT DEFAULT NULL COMMENT '回复人ID',
    replier_name VARCHAR(100) COMMENT '回复人名称',
    content VARCHAR(500) NOT NULL COMMENT '回复内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_review_reply_review (review_id),
    KEY idx_review_reply_review (review_id),
    KEY idx_review_reply_replier (replier_id),

    CONSTRAINT fk_review_reply_review
        FOREIGN KEY (review_id) REFERENCES product_reviews(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_review_reply_replier
        FOREIGN KEY (replier_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家回复表';

CREATE TABLE review_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价图片ID',
    review_id BIGINT NOT NULL COMMENT '评价ID',
    image_stage VARCHAR(20) NOT NULL DEFAULT 'INITIAL' COMMENT '图片阶段：INITIAL原评，APPEND追评',
    image_url VARCHAR(255) NOT NULL COMMENT '图片地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_review_image_review (review_id),
    KEY idx_review_image_stage (image_stage),

    CONSTRAINT fk_review_image_review
        FOREIGN KEY (review_id) REFERENCES product_reviews(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价图片表';

ALTER TABLE products
    ADD COLUMN shop_id BIGINT DEFAULT NULL COMMENT '所属店铺ID' AFTER brand_id,
    ADD CONSTRAINT fk_product_shop
        FOREIGN KEY (shop_id) REFERENCES shops(id)
        ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE order_items
    ADD COLUMN shop_id BIGINT DEFAULT NULL COMMENT '店铺ID' AFTER sku_id,
    ADD COLUMN shop_name VARCHAR(100) COMMENT '店铺名称快照' AFTER product_image;

SHOW TABLES;
