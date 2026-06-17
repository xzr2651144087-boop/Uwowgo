USE mall_system;

INSERT INTO shops (id, shop_name, shop_logo, slogan, description, status, created_at, updated_at) VALUES
    (1, 'Uwowgo数码旗舰店', 'https://picsum.photos/seed/shop-digital/300/300', '热门数码设备集中选', '主营手机、电脑、穿戴设备等热门数码商品。', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (2, 'Uwowgo生活小店', 'https://picsum.photos/seed/shop-home/300/300', '把日常好物装进生活', '主营厨房电器与品质生活类商品。', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO users (id, username, password, nickname, phone, email, role, status, created_at, updated_at) VALUES
    (1, 'admin', '123456', '平台管理员', '13800000000', 'admin@uwowgo.local', 'ADMIN', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (2, 'user1', '123456', '林小满', '13800000001', 'user1@uwowgo.local', 'CUSTOMER', 1, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (3, 'user2', '123456', '周星河', '13800000002', 'user2@uwowgo.local', 'CUSTOMER', 1, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO merchant_users (id, shop_id, user_id, role_in_shop, status, created_at) VALUES
    (1, 1, 1, 'OWNER', 1, NOW() - INTERVAL 10 DAY),
    (2, 2, 1, 'OWNER', 1, NOW() - INTERVAL 10 DAY);

INSERT INTO user_addresses (
    id, user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default, created_at, updated_at
) VALUES
    (1, 2, '林小满', '13800000001', '上海市', '上海市', '浦东新区', '张江高科技园区 88 号 16 楼', 1, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 1 DAY),
    (2, 2, '林小满', '13800000001', '江苏省', '苏州市', '工业园区', '独墅湖大道 200 号', 0, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 2 DAY),
    (3, 3, '周星河', '13800000002', '北京市', '北京市', '海淀区', '中关村大街 66 号', 1, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO categories (id, parent_id, category_name, sort_order, status, created_at, updated_at) VALUES
    (1, NULL, '数码电器', 1, 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (2, 1, '智能手机', 1, 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (3, 1, '笔记本电脑', 2, 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (4, NULL, '品质生活', 2, 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (5, 4, '厨房电器', 1, 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (6, 1, '智能穿戴', 3, 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY);

INSERT INTO brands (id, brand_name, logo_url, description, status, created_at, updated_at) VALUES
    (1, 'Apple', 'https://picsum.photos/seed/apple-logo/200/200', '以高端生态体验著称的科技品牌。', 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (2, 'HUAWEI', 'https://picsum.photos/seed/huawei-logo/200/200', '覆盖手机、穿戴与智慧办公的综合品牌。', 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (3, 'Xiaomi', 'https://picsum.photos/seed/xiaomi-logo/200/200', '主打高性价比与智能生态互联。', 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY),
    (4, 'Lenovo', 'https://picsum.photos/seed/lenovo-logo/200/200', '聚焦笔记本与办公场景的知名品牌。', 1, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 2 DAY);

INSERT INTO products (
    id, product_no, product_name, category_id, brand_id, main_image, description, status, sales_count, created_at, updated_at
) VALUES
    (1, 'SPU202406010001', 'Apple iPhone 15 Pro', 2, 1, 'https://picsum.photos/seed/iphone15pro/800/800', '旗舰级性能手机，支持高刷新率与专业影像拍摄。', 1, 128, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 1 DAY),
    (2, 'SPU202406010002', 'HUAWEI Mate 60 Pro', 2, 2, 'https://picsum.photos/seed/mate60pro/800/800', '高端商务旗舰，卫星通信与大屏体验兼具。', 1, 96, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 1 DAY),
    (3, 'SPU202406010003', 'Xiaomi 14', 2, 3, 'https://picsum.photos/seed/xiaomi14/800/800', '轻旗舰机型，兼顾性能、影像与日常便携。', 1, 88, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (4, 'SPU202406010004', 'Lenovo 小新 Pro 16', 3, 4, 'https://picsum.photos/seed/xiaoxin16/800/800', '适合课程展示的高颜值轻薄本，办公学习都顺手。', 1, 65, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (5, 'SPU202406010005', 'MacBook Air 13', 3, 1, 'https://picsum.photos/seed/macbookair13/800/800', '经典轻薄本，续航稳定，适合内容创作与移动办公。', 1, 52, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (6, 'SPU202406010006', 'Xiaomi 手环 9', 6, 3, 'https://picsum.photos/seed/band9/800/800', '入门级智能穿戴，支持运动健康监测。', 1, 210, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (7, 'SPU202406010007', 'HUAWEI Watch GT 5', 6, 2, 'https://picsum.photos/seed/watchgt5/800/800', '适合运动与商务场景的长续航智能手表。', 1, 74, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (8, 'SPU202406010008', 'Xiaomi 空气炸锅 6L', 5, 3, 'https://picsum.photos/seed/airfryer6l/800/800', '大容量厨房小家电，适合家庭轻烹饪。', 0, 31, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY);

UPDATE products SET shop_id = 1 WHERE id IN (1, 2, 3, 4, 5, 6, 7);
UPDATE products SET shop_id = 2 WHERE id IN (8);

INSERT INTO product_images (id, product_id, image_url, sort_order, is_main, created_at) VALUES
    (1, 1, 'https://picsum.photos/seed/iphone15pro-main/900/900', 1, 1, NOW() - INTERVAL 11 DAY),
    (2, 1, 'https://picsum.photos/seed/iphone15pro-side/900/900', 2, 0, NOW() - INTERVAL 11 DAY),
    (3, 2, 'https://picsum.photos/seed/mate60pro-main/900/900', 1, 1, NOW() - INTERVAL 11 DAY),
    (4, 3, 'https://picsum.photos/seed/xiaomi14-main/900/900', 1, 1, NOW() - INTERVAL 10 DAY),
    (5, 4, 'https://picsum.photos/seed/xiaoxin16-main/900/900', 1, 1, NOW() - INTERVAL 10 DAY),
    (6, 5, 'https://picsum.photos/seed/macbookair13-main/900/900', 1, 1, NOW() - INTERVAL 9 DAY),
    (7, 6, 'https://picsum.photos/seed/band9-main/900/900', 1, 1, NOW() - INTERVAL 9 DAY),
    (8, 7, 'https://picsum.photos/seed/watchgt5-main/900/900', 1, 1, NOW() - INTERVAL 9 DAY),
    (9, 8, 'https://picsum.photos/seed/airfryer6l-main/900/900', 1, 1, NOW() - INTERVAL 9 DAY);

INSERT INTO product_specs (id, product_id, spec_name, spec_value, sort_order, created_at) VALUES
    (1, 1, '芯片', 'A17 Pro', 1, NOW() - INTERVAL 11 DAY),
    (2, 1, '屏幕', '6.1 英寸 OLED', 2, NOW() - INTERVAL 11 DAY),
    (3, 2, '亮点', '卫星通信', 1, NOW() - INTERVAL 11 DAY),
    (4, 3, '影像', '徕卡光学镜头', 1, NOW() - INTERVAL 10 DAY),
    (5, 4, '屏幕', '16 英寸 2.5K', 1, NOW() - INTERVAL 10 DAY),
    (6, 4, '处理器', 'Intel Core 系列', 2, NOW() - INTERVAL 10 DAY),
    (7, 5, '芯片', 'Apple M 系列', 1, NOW() - INTERVAL 9 DAY),
    (8, 6, '续航', '最长 21 天', 1, NOW() - INTERVAL 9 DAY),
    (9, 7, '健康监测', '心率 / 睡眠 / 血氧', 1, NOW() - INTERVAL 9 DAY),
    (10, 8, '容量', '6L 大容量', 1, NOW() - INTERVAL 9 DAY);

INSERT INTO product_skus (
    id, product_id, sku_no, sku_name, price, original_price, stock, spec_data, status, created_at, updated_at
) VALUES
    (101, 1, 'SKU202406010101', '原色钛金属 256G', 8999.00, 9599.00, 25, '颜色:原色钛金属;存储:256G', 1, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 1 DAY),
    (102, 1, 'SKU202406010102', '黑色钛金属 512G', 10999.00, 11999.00, 18, '颜色:黑色钛金属;存储:512G', 1, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 1 DAY),
    (103, 2, 'SKU202406010103', '雅川青 12+512G', 6999.00, 7499.00, 30, '颜色:雅川青;内存:12+512G', 1, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 1 DAY),
    (104, 3, 'SKU202406010104', '黑色 12+256G', 4299.00, 4599.00, 40, '颜色:黑色;内存:12+256G', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (105, 3, 'SKU202406010105', '雪山粉 16+512G', 4699.00, 4999.00, 28, '颜色:雪山粉;内存:16+512G', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (106, 4, 'SKU202406010106', 'i5 / 16G / 1TB', 6499.00, 6999.00, 20, '处理器:i5;内存:16G;硬盘:1TB', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (107, 4, 'SKU202406010107', 'i7 / 32G / 1TB', 7999.00, 8599.00, 12, '处理器:i7;内存:32G;硬盘:1TB', 1, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
    (108, 5, 'SKU202406010108', '16G / 512G', 8999.00, 9499.00, 15, '内存:16G;硬盘:512G', 1, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (109, 6, 'SKU202406010109', '标准版 黑色', 299.00, 349.00, 100, '颜色:黑色;版本:标准版', 1, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (110, 6, 'SKU202406010110', 'NFC 版 银色', 349.00, 399.00, 80, '颜色:银色;版本:NFC', 0, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (111, 7, 'SKU202406010111', '曜石黑', 1588.00, 1799.00, 35, '颜色:曜石黑', 1, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (112, 8, 'SKU202406010112', '奶油白', 399.00, 449.00, 60, '颜色:奶油白', 1, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY),
    (113, 8, 'SKU202406010113', '薄荷绿', 399.00, 449.00, 45, '颜色:薄荷绿', 1, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO cart_items (id, user_id, product_id, sku_id, quantity, selected, created_at, updated_at) VALUES
    (1, 2, 1, 101, 1, 1, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 HOUR),
    (2, 2, 6, 109, 2, 1, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 50 MINUTE),
    (3, 2, 4, 106, 1, 0, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 40 MINUTE);

INSERT INTO coupons (
    id, coupon_name, coupon_type, discount_amount, discount_rate, min_amount, start_time, end_time, total_count, received_count, status, created_at, updated_at
) VALUES
    (1, '满 1000 减 200', 'AMOUNT', 200.00, NULL, 1000.00, NOW() - INTERVAL 15 DAY, NOW() + INTERVAL 45 DAY, 500, 2, 1, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 1 DAY),
    (2, '满 5000 享 9 折', 'DISCOUNT', 0.00, 9.00, 5000.00, NOW() - INTERVAL 15 DAY, NOW() + INTERVAL 45 DAY, 300, 1, 1, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO orders (
    id, order_no, user_id, address_id, total_amount, discount_amount, freight_amount, pay_amount,
    order_status, payment_status, remark, created_at, paid_at, shipped_at, received_at, completed_at, cancelled_at, updated_at
) VALUES
    (1, 'ORD202406050001', 3, 3, 6999.00, 200.00, 0.00, 6799.00, 'COMPLETED', 'PAID', '商务备用机采购', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY + INTERVAL 15 MINUTE, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR, NOW() - INTERVAL 2 DAY, NULL, NOW() - INTERVAL 2 DAY),
    (2, 'ORD202406080001', 2, 1, 8999.00, 0.00, 0.00, 8999.00, 'CREATED', 'UNPAID', '准备课程展示用设备', NOW() - INTERVAL 1 DAY, NULL, NULL, NULL, NULL, NULL, NOW() - INTERVAL 1 DAY);

INSERT INTO order_items (
    id, order_id, product_id, sku_id, product_name, sku_name, product_image, price, quantity, subtotal, created_at
) VALUES
    (1, 1, 2, 103, 'HUAWEI Mate 60 Pro', '雅川青 12+512G', 'https://picsum.photos/seed/mate60pro-main/900/900', 6999.00, 1, 6999.00, NOW() - INTERVAL 4 DAY),
    (2, 2, 5, 108, 'MacBook Air 13', '16G / 512G', 'https://picsum.photos/seed/macbookair13-main/900/900', 8999.00, 1, 8999.00, NOW() - INTERVAL 1 DAY);

UPDATE order_items SET shop_id = 1, shop_name = 'Uwowgo数码旗舰店' WHERE id IN (1, 2);

INSERT INTO user_coupons (id, user_id, coupon_id, status, received_at, used_at, order_id) VALUES
    (1, 2, 1, 'UNUSED', NOW() - INTERVAL 2 DAY, NULL, NULL),
    (2, 2, 2, 'UNUSED', NOW() - INTERVAL 1 DAY, NULL, NULL),
    (3, 3, 1, 'USED', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, 1);

INSERT INTO order_status_logs (id, order_id, old_status, new_status, operator_id, operator_type, remark, created_at) VALUES
    (1, 1, NULL, 'CREATED', 3, 'USER', '用户提交订单', NOW() - INTERVAL 4 DAY),
    (2, 1, 'CREATED', 'PAID', 3, 'USER', '完成模拟支付', NOW() - INTERVAL 4 DAY + INTERVAL 15 MINUTE),
    (3, 1, 'PAID', 'SHIPPED', 1, 'ADMIN', '商家发货', NOW() - INTERVAL 3 DAY),
    (4, 1, 'SHIPPED', 'RECEIVED', 3, 'USER', '用户确认收货', NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR),
    (5, 1, 'RECEIVED', 'COMPLETED', 3, 'USER', '订单完成', NOW() - INTERVAL 2 DAY),
    (6, 2, NULL, 'CREATED', 2, 'USER', '用户提交订单', NOW() - INTERVAL 1 DAY);

INSERT INTO payments (
    id, payment_no, order_id, user_id, pay_method, pay_amount, pay_status, paid_at, created_at, updated_at
) VALUES
    (1, 'PAY202406050001', 1, 3, 'ALIPAY', 6799.00, 'PAID', NOW() - INTERVAL 4 DAY + INTERVAL 15 MINUTE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY + INTERVAL 15 MINUTE);

INSERT INTO inventory_logs (
    id, sku_id, change_type, change_quantity, before_stock, after_stock, related_order_id, remark, created_at
) VALUES
    (1, 103, 'ORDER_DEDUCT', -1, 31, 30, 1, '用户下单扣减库存', NOW() - INTERVAL 4 DAY),
    (2, 108, 'ORDER_DEDUCT', -1, 16, 15, 2, '用户下单扣减库存', NOW() - INTERVAL 1 DAY);

INSERT INTO favorites (id, user_id, product_id, created_at) VALUES
    (1, 2, 1, NOW() - INTERVAL 2 DAY),
    (2, 2, 6, NOW() - INTERVAL 2 DAY),
    (3, 3, 2, NOW() - INTERVAL 3 DAY);

INSERT INTO shop_follows (id, shop_id, user_id, created_at) VALUES
    (1, 1, 2, NOW() - INTERVAL 2 DAY),
    (2, 1, 3, NOW() - INTERVAL 3 DAY),
    (3, 2, 2, NOW() - INTERVAL 1 DAY);

INSERT INTO product_reviews (
    id, user_id, product_id, order_item_id, rating, content, image_urls, status, created_at, updated_at
) VALUES
    (1, 3, 2, 1, 5, '信号稳定，影像表现很出色，适合日常办公和拍摄记录。', 'https://picsum.photos/seed/review1/600/400', 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY);

INSERT INTO review_image (id, review_id, image_stage, image_url, sort_order, created_at) VALUES
    (1, 1, 'INITIAL', 'https://picsum.photos/seed/review1-a/600/400', 1, NOW() - INTERVAL 2 DAY),
    (2, 1, 'INITIAL', 'https://picsum.photos/seed/review1-b/600/400', 2, NOW() - INTERVAL 2 DAY),
    (3, 1, 'APPEND', 'https://picsum.photos/seed/review1-c/600/400', 1, NOW() - INTERVAL 1 DAY);

INSERT INTO review_append (id, review_id, content, created_at, updated_at) VALUES
    (1, 1, '追评一下，系统流畅度和续航表现都很稳定。', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO review_reply (id, review_id, replier_id, replier_name, content, created_at, updated_at) VALUES
    (1, 1, 1, 'Uwowgo数码旗舰店', '感谢你的支持，后续有使用问题也欢迎随时联系客服。', NOW() - INTERVAL 20 HOUR, NOW() - INTERVAL 20 HOUR);

INSERT INTO after_sales (
    id, after_sale_no, order_id, order_item_id, user_id, service_type, reason, refund_amount, status, created_at, handled_at, updated_at
) VALUES
    (1, 'AS202406060001', 1, 1, 3, 'REFUND', '课程演示后调整采购计划', 6799.00, 'APPROVED', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 12 HOUR, NOW() - INTERVAL 12 HOUR);

INSERT INTO support_tickets (
    id, ticket_no, user_id, order_id, subject, status, last_message_at, created_at, updated_at
) VALUES
    (1, 'CS202406090001', 2, 2, '订单支付后多久发货', 'PROCESSING', NOW() - INTERVAL 4 HOUR, NOW() - INTERVAL 6 HOUR, NOW() - INTERVAL 4 HOUR);

INSERT INTO support_messages (
    id, ticket_id, sender_id, sender_role, content, created_at
) VALUES
    (1, 1, 2, 'CUSTOMER', '你好，我想确认一下这笔订单付款后大概多久可以安排发货？', NOW() - INTERVAL 6 HOUR),
    (2, 1, 1, 'ADMIN', '您好，这类笔记本通常会在支付完成后的 24 小时内安排发货。', NOW() - INTERVAL 4 HOUR);

INSERT INTO shipments (
    id, order_id, logistics_company, tracking_no, ship_status, shipped_at, signed_at, created_at, updated_at
) VALUES
    (1, 1, '顺丰速运', 'SF202406050001', 'SIGNED', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR);

INSERT INTO shipment_traces (
    id, shipment_id, trace_status, content, trace_time, sort_order, created_at
) VALUES
    (1, 1, 'PENDING_PICKUP', '商家已通知仓库备货，等待快递揽收', NOW() - INTERVAL 3 DAY - INTERVAL 2 HOUR, 1, NOW() - INTERVAL 3 DAY - INTERVAL 2 HOUR),
    (2, 1, 'IN_TRANSIT', '包裹已从上海浦东仓发出，正在运输中', NOW() - INTERVAL 3 DAY, 2, NOW() - INTERVAL 3 DAY),
    (3, 1, 'IN_TRANSIT', '包裹到达北京转运中心，正在分拣', NOW() - INTERVAL 2 DAY - INTERVAL 10 HOUR, 3, NOW() - INTERVAL 2 DAY - INTERVAL 10 HOUR),
    (4, 1, 'SIGNED', '用户已确认签收，配送完成', NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR, 4, NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR);

INSERT INTO browsing_history (
    id, user_id, product_id, view_count, created_at, updated_at
) VALUES
    (1, 2, 2, 3, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 HOUR),
    (2, 2, 5, 5, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 30 MINUTE),
    (3, 2, 7, 2, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 4 HOUR),
    (4, 3, 1, 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY);

INSERT INTO notifications (
    id, user_id, title, content, biz_type, biz_id, read_status, read_at, created_at
) VALUES
    (1, 2, '订单已创建', '订单 ORD202406080001 已创建，请尽快完成支付。', 'ORDER', 2, 0, NULL, NOW() - INTERVAL 1 DAY),
    (2, 2, '客服已回复', '工单 CS202406090001 收到新的客服回复。', 'SUPPORT', 1, 0, NULL, NOW() - INTERVAL 4 HOUR),
    (3, 3, '支付成功', '订单 ORD202406050001 支付成功，商家将尽快安排发货。', 'PAYMENT', 1, 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 4 DAY + INTERVAL 15 MINUTE),
    (4, 3, '订单已发货', '订单 ORD202406050001 已发货，物流公司：顺丰速运。', 'ORDER', 1, 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),
    (5, 3, '订单已签收', '订单 ORD202406050001 已签收，如有问题可申请售后。', 'ORDER', 1, 0, NULL, NOW() - INTERVAL 2 DAY - INTERVAL 6 HOUR),
    (6, 3, '售后申请已提交', '售后单 AS202406060001 已提交，等待平台处理。', 'AFTER_SALE', 1, 0, NULL, NOW() - INTERVAL 1 DAY);

INSERT INTO operation_logs (
    id, operator_id, operator_role, module_name, operation_type, description, request_ip, created_at
) VALUES
    (1, 1, 'ADMIN', '商品管理', '新增', '管理员初始化上架 Apple iPhone 15 Pro', '127.0.0.1', NOW() - INTERVAL 11 DAY),
    (2, 3, 'CUSTOMER', '订单管理', '下单', '用户 user2 提交订单 ORD202406050001', '127.0.0.1', NOW() - INTERVAL 4 DAY),
    (3, 3, 'CUSTOMER', '支付管理', '支付', '用户 user2 完成订单 ORD202406050001 支付', '127.0.0.1', NOW() - INTERVAL 4 DAY + INTERVAL 15 MINUTE),
    (4, 2, 'CUSTOMER', '订单管理', '下单', '用户 user1 提交订单 ORD202406080001', '127.0.0.1', NOW() - INTERVAL 1 DAY);
