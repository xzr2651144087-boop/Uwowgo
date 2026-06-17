package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.NoGenerator;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.OrderDto;
import com.example.uwowgo.dto.ShipmentDto;
import com.example.uwowgo.entity.AfterSale;
import com.example.uwowgo.entity.CartItem;
import com.example.uwowgo.entity.Coupon;
import com.example.uwowgo.entity.InventoryLog;
import com.example.uwowgo.entity.OrderEntity;
import com.example.uwowgo.entity.OrderItem;
import com.example.uwowgo.entity.OrderStatusLog;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductReview;
import com.example.uwowgo.entity.ProductSku;
import com.example.uwowgo.entity.ReviewAppend;
import com.example.uwowgo.entity.Shop;
import com.example.uwowgo.entity.Shipment;
import com.example.uwowgo.entity.ShipmentTrace;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.entity.UserAddress;
import com.example.uwowgo.entity.UserCoupon;
import com.example.uwowgo.repository.AfterSaleRepository;
import com.example.uwowgo.repository.CartItemRepository;
import com.example.uwowgo.repository.CouponRepository;
import com.example.uwowgo.repository.InventoryLogRepository;
import com.example.uwowgo.repository.OrderItemRepository;
import com.example.uwowgo.repository.OrderRepository;
import com.example.uwowgo.repository.OrderStatusLogRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductReviewRepository;
import com.example.uwowgo.repository.ProductSkuRepository;
import com.example.uwowgo.repository.ReviewAppendRepository;
import com.example.uwowgo.repository.ShopRepository;
import com.example.uwowgo.repository.ShipmentRepository;
import com.example.uwowgo.repository.ShipmentTraceRepository;
import com.example.uwowgo.repository.UserAddressRepository;
import com.example.uwowgo.repository.UserCouponRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.NotificationService;
import com.example.uwowgo.service.OperationLogService;
import com.example.uwowgo.service.OrderService;
import com.example.uwowgo.vo.OrderVo;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private static final BigDecimal FREE_FREIGHT_LINE = new BigDecimal("99.00");
    private static final BigDecimal DEFAULT_FREIGHT = new BigDecimal("12.00");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusLogRepository orderStatusLogRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final ProductReviewRepository productReviewRepository;
    private final ReviewAppendRepository reviewAppendRepository;
    private final AfterSaleRepository afterSaleRepository;
    private final ShopRepository shopRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentTraceRepository shipmentTraceRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final UserRepository userRepository;
    private final UserAddressRepository userAddressRepository;
    private final UserCouponRepository userCouponRepository;
    private final CouponRepository couponRepository;
    private final NotificationService notificationService;
    private final OperationLogService operationLogService;

    @Override
    @Transactional
    public OrderVo.OrderDetail createOrderFromCart(OrderDto.CreateFromCartRequest request) {
        User user = getUser(request.userId());
        UserAddress address = userAddressRepository.findByIdAndUserId(request.addressId(), request.userId())
            .orElseThrow(() -> new BusinessException("收货地址不存在"));
        List<CartItem> selectedItems = cartItemRepository.findByUserIdAndSelectedOrderByUpdatedAtDesc(request.userId(), 1);
        if (selectedItems.isEmpty()) {
            throw new BusinessException("购物车中没有已选中的商品");
        }

        Map<Long, Product> productMap = productRepository.findAllById(
            selectedItems.stream().map(CartItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, Shop> shopMap = shopRepository.findAllById(
            productMap.values().stream().map(Product::getShopId).filter(Objects::nonNull).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Shop::getId, Function.identity()));

        List<Long> skuIds = selectedItems.stream().map(CartItem::getSkuId).distinct().toList();
        Map<Long, ProductSku> skuMap = productSkuRepository.findLockedByIds(skuIds)
            .stream()
            .collect(Collectors.toMap(ProductSku::getId, Function.identity()));

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : selectedItems) {
            Product product = productMap.get(item.getProductId());
            ProductSku sku = skuMap.get(item.getSkuId());
            validateOrderItem(product, sku, item.getQuantity());
            totalAmount = totalAmount.add(sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        UserCoupon userCoupon = null;
        Coupon coupon = null;
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (request.userCouponId() != null) {
            userCoupon = userCouponRepository.findByIdAndUserId(request.userCouponId(), request.userId())
                .orElseThrow(() -> new BusinessException("用户优惠券不存在"));
            if (!"UNUSED".equals(userCoupon.getStatus())) {
                throw new BusinessException("优惠券当前不可用");
            }
            coupon = couponRepository.findById(userCoupon.getCouponId())
                .orElseThrow(() -> new BusinessException("优惠券不存在"));
            discountAmount = calculateDiscount(totalAmount, coupon);
        }

        BigDecimal freightAmount = totalAmount.compareTo(FREE_FREIGHT_LINE) >= 0 ? BigDecimal.ZERO : DEFAULT_FREIGHT;
        BigDecimal payAmount = totalAmount.subtract(discountAmount).add(freightAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        OrderEntity order = orderRepository.save(OrderEntity.builder()
            .orderNo(NoGenerator.generate("ORD"))
            .userId(user.getId())
            .addressId(address.getId())
            .totalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP))
            .discountAmount(discountAmount.setScale(2, RoundingMode.HALF_UP))
            .freightAmount(freightAmount.setScale(2, RoundingMode.HALF_UP))
            .payAmount(payAmount.setScale(2, RoundingMode.HALF_UP))
            .orderStatus("CREATED")
            .paymentStatus("UNPAID")
            .remark(request.remark())
            .build());

        List<OrderItem> orderItems = new ArrayList<>();
        List<InventoryLog> inventoryLogs = new ArrayList<>();
        List<ProductSku> updatedSkus = new ArrayList<>();
        for (CartItem item : selectedItems) {
            Product product = productMap.get(item.getProductId());
            ProductSku sku = skuMap.get(item.getSkuId());
            BigDecimal subtotal = sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            orderItems.add(OrderItem.builder()
                .orderId(order.getId())
                .productId(product.getId())
                .skuId(sku.getId())
                .shopId(product.getShopId())
                .shopName(resolveShopName(product.getShopId(), shopMap))
                .productName(product.getProductName())
                .skuName(sku.getSkuName())
                .productImage(product.getMainImage())
                .price(sku.getPrice())
                .quantity(item.getQuantity())
                .subtotal(subtotal.setScale(2, RoundingMode.HALF_UP))
                .build());

            int beforeStock = sku.getStock();
            int afterStock = beforeStock - item.getQuantity();
            sku.setStock(afterStock);
            updatedSkus.add(sku);
            inventoryLogs.add(InventoryLog.builder()
                .skuId(sku.getId())
                .changeType("ORDER_DEDUCT")
                .changeQuantity(-item.getQuantity())
                .beforeStock(beforeStock)
                .afterStock(afterStock)
                .relatedOrderId(order.getId())
                .remark("用户下单扣减库存")
                .build());
        }

        orderItemRepository.saveAll(orderItems);
        productSkuRepository.saveAll(updatedSkus);
        inventoryLogRepository.saveAll(inventoryLogs);

        if (userCoupon != null) {
            userCoupon.setStatus("USED");
            userCoupon.setUsedAt(LocalDateTime.now());
            userCoupon.setOrderId(order.getId());
            userCouponRepository.save(userCoupon);
        }

        orderStatusLogRepository.save(OrderStatusLog.builder()
            .orderId(order.getId())
            .oldStatus(null)
            .newStatus("CREATED")
            .operatorId(request.userId())
            .operatorType("USER")
            .remark("用户提交订单")
            .build());

        cartItemRepository.deleteAll(selectedItems);
        notificationService.create(user.getId(), "订单已创建", "订单 " + order.getOrderNo() + " 已创建，请尽快完成支付。", "ORDER", order.getId());
        operationLogService.log("订单管理", "下单", "用户 " + user.getUsername() + " 提交订单 " + order.getOrderNo());
        return getOrderDetail(order.getId());
    }

    @Override
    public PageResult<OrderVo.OrderListItem> getUserOrders(Long userId, String orderStatus, int page, int size) {
        Specification<OrderEntity> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("userId"), userId));
            if (StringUtils.hasText(orderStatus)) {
                predicates.add(cb.equal(root.get("orderStatus"), orderStatus));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Page<OrderEntity> orderPage = orderRepository.findAll(
            specification,
            PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return buildOrderListPage(orderPage, Math.max(page, 1), size);
    }

    @Override
    public PageResult<OrderVo.OrderListItem> getAdminOrders(
        String keyword,
        String orderStatus,
        String paymentStatus,
        int page,
        int size
    ) {
        List<Long> matchedUserIds = StringUtils.hasText(keyword)
            ? userRepository.findByUsernameContainingIgnoreCaseOrNicknameContainingIgnoreCase(keyword.trim(), keyword.trim())
            .stream()
            .map(User::getId)
            .toList()
            : List.of();

        Specification<OrderEntity> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                Predicate orderNoLike = cb.like(root.get("orderNo"), "%" + keyword.trim() + "%");
                if (!matchedUserIds.isEmpty()) {
                    predicates.add(cb.or(orderNoLike, root.get("userId").in(matchedUserIds)));
                } else {
                    predicates.add(orderNoLike);
                }
            }
            if (StringUtils.hasText(orderStatus)) {
                predicates.add(cb.equal(root.get("orderStatus"), orderStatus));
            }
            if (StringUtils.hasText(paymentStatus)) {
                predicates.add(cb.equal(root.get("paymentStatus"), paymentStatus));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<OrderEntity> orderPage = orderRepository.findAll(
            specification,
            PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return buildOrderListPage(orderPage, Math.max(page, 1), size);
    }

    @Override
    public OrderVo.OrderDetail getOrderDetail(Long id) {
        OrderEntity order = getOrder(id);
        User user = getUser(order.getUserId());
        UserAddress address = order.getAddressId() == null ? null : userAddressRepository.findById(order.getAddressId()).orElse(null);
        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(order.getId());
        List<OrderStatusLog> logs = orderStatusLogRepository.findByOrderIdOrderByCreatedAtAsc(order.getId());
        Shipment shipment = shipmentRepository.findByOrderId(order.getId()).orElse(null);

        return new OrderVo.OrderDetail(
            order.getId(),
            order.getOrderNo(),
            order.getUserId(),
            user.getUsername(),
            order.getTotalAmount(),
            order.getDiscountAmount(),
            order.getFreightAmount(),
            order.getPayAmount(),
            order.getOrderStatus(),
            order.getPaymentStatus(),
            order.getRemark(),
            order.getCreatedAt(),
            order.getPaidAt(),
            order.getShippedAt(),
            order.getReceivedAt(),
            order.getCompletedAt(),
            order.getCancelledAt(),
            address == null ? null : new OrderVo.AddressSnapshot(
                address.getId(),
                address.getReceiverName(),
                address.getReceiverPhone(),
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetailAddress()
            ),
            buildShipmentView(shipment),
            buildOrderItemViews(items),
            logs.stream().map(log -> new OrderVo.OrderStatusLogView(
                log.getId(),
                log.getOldStatus(),
                log.getNewStatus(),
                log.getOperatorId(),
                log.getOperatorType(),
                log.getRemark(),
                log.getCreatedAt()
            )).toList()
        );
    }

    @Override
    @Transactional
    public OrderVo.OrderDetail cancelOrder(Long id, Long operatorId, String operatorType) {
        OrderEntity order = getOrder(id);
        if (operatorId != null && !"ADMIN".equalsIgnoreCase(operatorType) && !Objects.equals(order.getUserId(), operatorId)) {
            throw new BusinessException("无权取消该订单");
        }
        if ("CANCELLED".equals(order.getOrderStatus())) {
            throw new BusinessException("订单已取消");
        }
        if (!"CREATED".equals(order.getOrderStatus())) {
            throw new BusinessException("只有待支付订单可以取消");
        }

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(order.getId());
        Map<Long, ProductSku> skuMap = productSkuRepository.findLockedByIds(
            items.stream().map(OrderItem::getSkuId).distinct().toList()
        ).stream().collect(Collectors.toMap(ProductSku::getId, Function.identity()));

        List<ProductSku> updatedSkus = new ArrayList<>();
        List<InventoryLog> inventoryLogs = new ArrayList<>();
        for (OrderItem item : items) {
            ProductSku sku = skuMap.get(item.getSkuId());
            if (sku == null) {
                continue;
            }
            int beforeStock = sku.getStock();
            int afterStock = beforeStock + item.getQuantity();
            sku.setStock(afterStock);
            updatedSkus.add(sku);
            inventoryLogs.add(InventoryLog.builder()
                .skuId(sku.getId())
                .changeType("CANCEL_BACK")
                .changeQuantity(item.getQuantity())
                .beforeStock(beforeStock)
                .afterStock(afterStock)
                .relatedOrderId(order.getId())
                .remark("取消订单回滚库存")
                .build());
        }
        productSkuRepository.saveAll(updatedSkus);
        inventoryLogRepository.saveAll(inventoryLogs);

        userCouponRepository.findByOrderId(order.getId()).ifPresent(userCoupon -> {
            userCoupon.setStatus("UNUSED");
            userCoupon.setUsedAt(null);
            userCoupon.setOrderId(null);
            userCouponRepository.save(userCoupon);
        });

        String oldStatus = order.getOrderStatus();
        order.setOrderStatus("CANCELLED");
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);
        orderStatusLogRepository.save(OrderStatusLog.builder()
            .orderId(order.getId())
            .oldStatus(oldStatus)
            .newStatus("CANCELLED")
            .operatorId(operatorId)
            .operatorType(StringUtils.hasText(operatorType) ? operatorType.toUpperCase() : "USER")
            .remark("取消订单")
            .build());
        notificationService.create(order.getUserId(), "订单已取消", "订单 " + order.getOrderNo() + " 已取消。", "ORDER", order.getId());
        operationLogService.log("订单管理", "取消订单", "取消订单 " + order.getOrderNo());
        return getOrderDetail(order.getId());
    }

    @Override
    @Transactional
    public OrderVo.OrderDetail shipOrder(Long id, ShipmentDto.ShipRequest request, Long operatorId, String operatorType) {
        OrderEntity order = getOrder(id);
        if (!"ADMIN".equalsIgnoreCase(operatorType)) {
            throw new BusinessException("只有管理员可以发货");
        }
        if (!"PAID".equals(order.getOrderStatus())) {
            throw new BusinessException("只有待发货订单才能发货");
        }
        if (shipmentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BusinessException("该订单已存在物流信息");
        }

        LocalDateTime now = LocalDateTime.now();
        String logisticsCompany = request.logisticsCompany().trim();
        String trackingNo = request.trackingNo().trim();

        order.setOrderStatus("SHIPPED");
        order.setShippedAt(now);
        orderRepository.save(order);

        Shipment shipment = shipmentRepository.save(Shipment.builder()
            .orderId(order.getId())
            .logisticsCompany(logisticsCompany)
            .trackingNo(trackingNo)
            .shipStatus("IN_TRANSIT")
            .shippedAt(now)
            .build());

        shipmentTraceRepository.saveAll(List.of(
            ShipmentTrace.builder()
                .shipmentId(shipment.getId())
                .traceStatus("PENDING_PICKUP")
                .content(logisticsCompany + " 已揽收订单，运单号 " + trackingNo)
                .traceTime(now.minusMinutes(12))
                .sortOrder(1)
                .build(),
            ShipmentTrace.builder()
                .shipmentId(shipment.getId())
                .traceStatus("IN_TRANSIT")
                .content("包裹已从仓库发出，正在运输途中")
                .traceTime(now)
                .sortOrder(2)
                .build()
        ));

        orderStatusLogRepository.save(OrderStatusLog.builder()
            .orderId(order.getId())
            .oldStatus("PAID")
            .newStatus("SHIPPED")
            .operatorId(operatorId)
            .operatorType("ADMIN")
            .remark("商家发货，物流公司：" + logisticsCompany + "，运单号：" + trackingNo)
            .build());
        notificationService.create(
            order.getUserId(),
            "订单已发货",
            "订单 " + order.getOrderNo() + " 已由 " + logisticsCompany + " 发出，运单号：" + trackingNo,
            "ORDER",
            order.getId()
        );
        operationLogService.log("订单管理", "订单发货", "订单 " + order.getOrderNo() + " 已发货");
        return getOrderDetail(order.getId());
    }

    @Override
    @Transactional
    public OrderVo.OrderDetail updateOrderStatus(Long id, String orderStatus, Long operatorId, String operatorType) {
        OrderEntity order = getOrder(id);
        String targetStatus = orderStatus == null ? null : orderStatus.trim().toUpperCase();
        if (!StringUtils.hasText(targetStatus)) {
            throw new BusinessException("订单状态不能为空");
        }

        if ("CANCELLED".equals(targetStatus)) {
            return cancelOrder(id, operatorId, operatorType);
        }
        if ("PAID".equals(targetStatus) && !"PAID".equals(order.getPaymentStatus())) {
            throw new BusinessException("请通过支付接口完成支付");
        }
        if ("SHIPPED".equals(targetStatus)) {
            throw new BusinessException("请通过发货接口填写物流信息后再发货");
        }
        if ("RECEIVED".equals(targetStatus) && !"SHIPPED".equals(order.getOrderStatus())) {
            throw new BusinessException("只有待收货订单才能确认收货");
        }
        if ("RECEIVED".equals(targetStatus)
            && operatorId != null
            && !"ADMIN".equalsIgnoreCase(operatorType)
            && !Objects.equals(order.getUserId(), operatorId)) {
            throw new BusinessException("无权确认该订单收货");
        }
        if ("COMPLETED".equals(targetStatus) && !"RECEIVED".equals(order.getOrderStatus())) {
            throw new BusinessException("只有已签收订单才能完成");
        }
        if ("COMPLETED".equals(targetStatus)
            && operatorId != null
            && !"ADMIN".equalsIgnoreCase(operatorType)
            && !Objects.equals(order.getUserId(), operatorId)) {
            throw new BusinessException("无权完成该订单");
        }

        String oldStatus = order.getOrderStatus();
        order.setOrderStatus(targetStatus);
        if ("RECEIVED".equals(targetStatus)) {
            order.setReceivedAt(LocalDateTime.now());
            shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
                shipment.setShipStatus("SIGNED");
                shipment.setSignedAt(order.getReceivedAt());
                shipmentRepository.save(shipment);
                shipmentTraceRepository.save(ShipmentTrace.builder()
                    .shipmentId(shipment.getId())
                    .traceStatus("SIGNED")
                    .content("用户已确认签收")
                    .traceTime(order.getReceivedAt())
                    .sortOrder(99)
                    .build());
            });
        }
        if ("COMPLETED".equals(targetStatus)) {
            order.setCompletedAt(LocalDateTime.now());
        }
        orderRepository.save(order);

        orderStatusLogRepository.save(OrderStatusLog.builder()
            .orderId(order.getId())
            .oldStatus(oldStatus)
            .newStatus(targetStatus)
            .operatorId(operatorId)
            .operatorType(StringUtils.hasText(operatorType) ? operatorType.toUpperCase() : "ADMIN")
            .remark(buildStatusRemark(targetStatus))
            .build());

        if ("RECEIVED".equals(targetStatus)) {
            notificationService.create(order.getUserId(), "订单已签收", "订单 " + order.getOrderNo() + " 已签收。", "ORDER", order.getId());
        }
        if ("COMPLETED".equals(targetStatus)) {
            notificationService.create(order.getUserId(), "订单已完成", "订单 " + order.getOrderNo() + " 已完成，欢迎继续选购。", "ORDER", order.getId());
        }
        return getOrderDetail(order.getId());
    }

    private PageResult<OrderVo.OrderListItem> buildOrderListPage(Page<OrderEntity> orderPage, int page, int size) {
        List<OrderEntity> orders = orderPage.getContent();
        Collection<Long> userIds = orders.stream().map(OrderEntity::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = userRepository.findAllById(userIds).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Long, List<OrderItem>> orderItemMap = orderItemRepository.findByOrderIdIn(
            orders.stream().map(OrderEntity::getId).toList()
        ).stream().collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<OrderVo.OrderListItem> records = orders.stream()
            .sorted(Comparator.comparing(OrderEntity::getCreatedAt).reversed())
            .map(order -> {
                List<OrderVo.OrderItemView> itemViews = buildOrderItemViews(orderItemMap.getOrDefault(order.getId(), List.of()));
                User user = userMap.get(order.getUserId());
                return new OrderVo.OrderListItem(
                    order.getId(),
                    order.getOrderNo(),
                    user == null ? null : user.getUsername(),
                    order.getTotalAmount(),
                    order.getDiscountAmount(),
                    order.getFreightAmount(),
                    order.getPayAmount(),
                    order.getOrderStatus(),
                    order.getPaymentStatus(),
                    order.getCreatedAt(),
                    itemViews.size(),
                    itemViews
                );
            })
            .toList();

        return new PageResult<>(records, orderPage.getTotalElements(), page, size);
    }

    private BigDecimal calculateDiscount(BigDecimal totalAmount, Coupon coupon) {
        if (coupon.getStatus() == null || coupon.getStatus() == 0) {
            throw new BusinessException("优惠券已停用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BusinessException("优惠券不在有效期内");
        }
        if (totalAmount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BusinessException("当前订单未达到优惠券使用门槛");
        }
        if ("AMOUNT".equalsIgnoreCase(coupon.getCouponType())) {
            return coupon.getDiscountAmount();
        }
        if ("DISCOUNT".equalsIgnoreCase(coupon.getCouponType()) && coupon.getDiscountRate() != null) {
            BigDecimal payRatio = coupon.getDiscountRate().divide(new BigDecimal("10"), 4, RoundingMode.HALF_UP);
            return totalAmount.subtract(totalAmount.multiply(payRatio)).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private void validateOrderItem(Product product, ProductSku sku, Integer quantity) {
        if (product == null || product.getStatus() == null || product.getStatus() == 0) {
            throw new BusinessException("存在已下架商品，无法下单");
        }
        if (sku == null || sku.getStatus() == null || sku.getStatus() == 0) {
            throw new BusinessException("存在不可售 SKU，无法下单");
        }
        if (!Objects.equals(product.getId(), sku.getProductId())) {
            throw new BusinessException("商品与 SKU 不匹配");
        }
        if (sku.getStock() < quantity) {
            throw new BusinessException("商品库存不足");
        }
    }

    private OrderEntity getOrder(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
    }

    private List<OrderVo.OrderItemView> buildOrderItemViews(List<OrderItem> items) {
        if (items.isEmpty()) {
            return List.of();
        }
        List<Long> orderItemIds = items.stream().map(OrderItem::getId).toList();
        Map<Long, ProductReview> reviewMap = productReviewRepository.findByOrderItemIdIn(orderItemIds).stream()
            .collect(Collectors.toMap(ProductReview::getOrderItemId, Function.identity(), (left, right) -> left));
        Map<Long, ReviewAppend> reviewAppendMap = reviewAppendRepository.findByReviewIdIn(
            reviewMap.values().stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.toMap(ReviewAppend::getReviewId, Function.identity(), (left, right) -> left));
        Map<Long, AfterSale> afterSaleMap = afterSaleRepository.findByOrderItemIdIn(orderItemIds).stream()
            .collect(Collectors.toMap(AfterSale::getOrderItemId, Function.identity(), (left, right) -> left));

        return items.stream()
            .sorted(Comparator.comparing(OrderItem::getId))
            .map(item -> toOrderItemVo(
                item,
                reviewMap.get(item.getId()),
                reviewAppendMap,
                afterSaleMap.get(item.getId())
            ))
            .toList();
    }

    private OrderVo.OrderItemView toOrderItemVo(
        OrderItem item,
        ProductReview review,
        Map<Long, ReviewAppend> reviewAppendMap,
        AfterSale afterSale
    ) {
        return new OrderVo.OrderItemView(
            item.getId(),
            item.getProductId(),
            item.getSkuId(),
            item.getShopId(),
            item.getShopName(),
            item.getProductName(),
            item.getSkuName(),
            item.getProductImage(),
            item.getPrice(),
            item.getQuantity(),
            item.getSubtotal(),
            review == null ? null : review.getId(),
            review != null && reviewAppendMap.containsKey(review.getId()),
            afterSale == null ? null : afterSale.getId(),
            afterSale == null ? null : afterSale.getStatus()
        );
    }

    private String resolveShopName(Long shopId, Map<Long, Shop> shopMap) {
        if (shopId == null) {
            return null;
        }
        Shop shop = shopMap.get(shopId);
        return shop == null ? null : shop.getShopName();
    }

    private OrderVo.ShipmentView buildShipmentView(Shipment shipment) {
        if (shipment == null) {
            return null;
        }
        List<OrderVo.ShipmentTraceView> traces = shipmentTraceRepository.findByShipmentIdOrderByTraceTimeAscIdAsc(shipment.getId())
            .stream()
            .map(trace -> new OrderVo.ShipmentTraceView(
                trace.getId(),
                trace.getTraceStatus(),
                trace.getContent(),
                trace.getTraceTime()
            ))
            .toList();
        return new OrderVo.ShipmentView(
            shipment.getId(),
            shipment.getLogisticsCompany(),
            shipment.getTrackingNo(),
            shipment.getShipStatus(),
            shipment.getShippedAt(),
            shipment.getSignedAt(),
            traces
        );
    }

    private String buildStatusRemark(String targetStatus) {
        return switch (targetStatus) {
            case "RECEIVED" -> "用户确认收货";
            case "COMPLETED" -> "订单完成";
            default -> "更新订单状态";
        };
    }
}
