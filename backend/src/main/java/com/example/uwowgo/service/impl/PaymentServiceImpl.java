package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.NoGenerator;
import com.example.uwowgo.dto.PaymentDto;
import com.example.uwowgo.entity.OrderEntity;
import com.example.uwowgo.entity.OrderItem;
import com.example.uwowgo.entity.OrderStatusLog;
import com.example.uwowgo.entity.Payment;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.repository.OrderItemRepository;
import com.example.uwowgo.repository.OrderRepository;
import com.example.uwowgo.repository.OrderStatusLogRepository;
import com.example.uwowgo.repository.PaymentRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.service.NotificationService;
import com.example.uwowgo.service.OperationLogService;
import com.example.uwowgo.service.PaymentService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusLogRepository orderStatusLogRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final OperationLogService operationLogService;

    @Override
    @Transactional
    public Map<String, Object> pay(PaymentDto.PayRequest request) {
        OrderEntity order = orderRepository.findByIdAndUserId(request.orderId(), request.userId())
            .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!"CREATED".equals(order.getOrderStatus()) || !"UNPAID".equals(order.getPaymentStatus())) {
            throw new BusinessException("当前订单状态不允许支付");
        }

        LocalDateTime now = LocalDateTime.now();
        Payment payment = paymentRepository.findByOrderId(order.getId()).orElseGet(() -> Payment.builder()
            .orderId(order.getId())
            .userId(order.getUserId())
            .paymentNo(NoGenerator.generate("PAY"))
            .build());
        payment.setPayMethod(request.payMethod());
        payment.setPayAmount(order.getPayAmount());
        payment.setPayStatus("PAID");
        payment.setPaidAt(now);
        paymentRepository.save(payment);

        order.setPaymentStatus("PAID");
        order.setOrderStatus("PAID");
        order.setPaidAt(now);
        orderRepository.save(order);
        orderStatusLogRepository.save(OrderStatusLog.builder()
            .orderId(order.getId())
            .oldStatus("CREATED")
            .newStatus("PAID")
            .operatorId(request.userId())
            .operatorType("USER")
            .remark("用户完成模拟支付")
            .build());

        List<OrderItem> orderItems = orderItemRepository.findByOrderIdOrderByIdAsc(order.getId());
        Map<Long, Integer> salesMap = orderItems.stream()
            .collect(Collectors.groupingBy(OrderItem::getProductId, Collectors.summingInt(OrderItem::getQuantity)));
        Map<Long, Product> productMap = productRepository.findAllById(salesMap.keySet()).stream()
            .collect(Collectors.toMap(Product::getId, Function.identity()));
        productMap.forEach((productId, product) -> product.setSalesCount(
            (Objects.requireNonNullElse(product.getSalesCount(), 0)) + salesMap.getOrDefault(productId, 0)
        ));
        productRepository.saveAll(productMap.values());

        notificationService.create(
            order.getUserId(),
            "支付成功",
            "订单 " + order.getOrderNo() + " 已支付成功，商家将尽快安排发货。",
            "PAYMENT",
            payment.getId()
        );
        operationLogService.log("支付管理", "支付", "订单 " + order.getOrderNo() + " 完成支付");
        return Map.of(
            "orderId", order.getId(),
            "orderNo", order.getOrderNo(),
            "paymentNo", payment.getPaymentNo(),
            "payMethod", payment.getPayMethod(),
            "payStatus", payment.getPayStatus(),
            "paidAt", payment.getPaidAt(),
            "orderStatus", order.getOrderStatus(),
            "paymentStatus", order.getPaymentStatus()
        );
    }
}
