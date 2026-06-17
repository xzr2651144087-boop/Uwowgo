USE mall_system;

CREATE TABLE IF NOT EXISTS shops (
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

CREATE TABLE IF NOT EXISTS merchant_users (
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

CREATE TABLE IF NOT EXISTS shop_follows (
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

CREATE TABLE IF NOT EXISTS review_append (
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

CREATE TABLE IF NOT EXISTS review_reply (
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

CREATE TABLE IF NOT EXISTS review_image (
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
    ADD COLUMN IF NOT EXISTS shop_id BIGINT DEFAULT NULL COMMENT '所属店铺ID' AFTER brand_id;

ALTER TABLE products
    ADD CONSTRAINT fk_product_shop
        FOREIGN KEY (shop_id) REFERENCES shops(id)
        ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE order_items
    ADD COLUMN IF NOT EXISTS shop_id BIGINT DEFAULT NULL COMMENT '店铺ID' AFTER sku_id,
    ADD COLUMN IF NOT EXISTS shop_name VARCHAR(100) COMMENT '店铺名称快照' AFTER product_image;
