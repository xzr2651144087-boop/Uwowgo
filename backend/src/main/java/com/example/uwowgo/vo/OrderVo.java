package com.example.uwowgo.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class OrderVo {
    private OrderVo() {
    }

    public record OrderItemView(
        Long id,
        Long productId,
        Long skuId,
        Long shopId,
        String shopName,
        String productName,
        String skuName,
        String productImage,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal,
        Long reviewId,
        Boolean reviewAppended,
        Long afterSaleId,
        String afterSaleStatus
    ) {
    }

    public record OrderStatusLogView(
        Long id,
        String oldStatus,
        String newStatus,
        Long operatorId,
        String operatorType,
        String remark,
        LocalDateTime createdAt
    ) {
    }

    public record AddressSnapshot(
        Long id,
        String receiverName,
        String receiverPhone,
        String province,
        String city,
        String district,
        String detailAddress
    ) {
    }

    public record ShipmentTraceView(
        Long id,
        String traceStatus,
        String content,
        LocalDateTime traceTime
    ) {
    }

    public record ShipmentView(
        Long id,
        String logisticsCompany,
        String trackingNo,
        String shipStatus,
        LocalDateTime shippedAt,
        LocalDateTime signedAt,
        List<ShipmentTraceView> traces
    ) {
    }

    public record OrderListItem(
        Long id,
        String orderNo,
        String username,
        BigDecimal totalAmount,
        BigDecimal discountAmount,
        BigDecimal freightAmount,
        BigDecimal payAmount,
        String orderStatus,
        String paymentStatus,
        LocalDateTime createdAt,
        Integer itemCount,
        List<OrderItemView> items
    ) {
    }

    public record OrderDetail(
        Long id,
        String orderNo,
        Long userId,
        String username,
        BigDecimal totalAmount,
        BigDecimal discountAmount,
        BigDecimal freightAmount,
        BigDecimal payAmount,
        String orderStatus,
        String paymentStatus,
        String remark,
        LocalDateTime createdAt,
        LocalDateTime paidAt,
        LocalDateTime shippedAt,
        LocalDateTime receivedAt,
        LocalDateTime completedAt,
        LocalDateTime cancelledAt,
        AddressSnapshot address,
        ShipmentView shipment,
        List<OrderItemView> items,
        List<OrderStatusLogView> logs
    ) {
    }
}
