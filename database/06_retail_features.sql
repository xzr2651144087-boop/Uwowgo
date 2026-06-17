USE mall_system;

CREATE TABLE IF NOT EXISTS shipments (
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

CREATE TABLE IF NOT EXISTS shipment_traces (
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

CREATE TABLE IF NOT EXISTS browsing_history (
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

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(120) NOT NULL COMMENT '消息标题',
    content VARCHAR(500) NOT NULL COMMENT '消息内容',
    biz_type VARCHAR(30) COMMENT '业务类型',
    biz_id BIGINT DEFAULT NULL COMMENT '业务ID',
    read_status TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读',
    read_at DATETIME DEFAULT NULL COMMENT '已读时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    KEY idx_notification_user (user_id),
    KEY idx_notification_read_status (read_status),
    KEY idx_notification_created_at (created_at),

    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';
