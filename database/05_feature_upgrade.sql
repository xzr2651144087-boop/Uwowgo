USE mall_system;

ALTER TABLE orders
    MODIFY COLUMN order_status VARCHAR(30) NOT NULL DEFAULT 'CREATED' COMMENT '订单状态：CREATED待支付，PAID待发货，SHIPPED待收货，RECEIVED已签收，COMPLETED已完成，CANCELLED已取消',
    ADD COLUMN received_at DATETIME DEFAULT NULL COMMENT '签收时间' AFTER shipped_at;

ALTER TABLE after_sales
    MODIFY COLUMN service_type VARCHAR(30) NOT NULL DEFAULT 'REFUND' COMMENT '售后类型：REFUND仅退款，RETURN_REFUND退货退款，EXCHANGE换货';

CREATE TABLE IF NOT EXISTS support_tickets (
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

CREATE TABLE IF NOT EXISTS support_messages (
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
