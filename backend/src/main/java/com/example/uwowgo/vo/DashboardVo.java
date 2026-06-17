package com.example.uwowgo.vo;

import java.math.BigDecimal;
import java.util.List;

public final class DashboardVo {
    private DashboardVo() {
    }

    public record TrendPoint(String label, Long orderCount, BigDecimal salesAmount) {
    }

    public record RecentOrder(
        Long id,
        String orderNo,
        String username,
        BigDecimal payAmount,
        String orderStatus,
        String paymentStatus,
        String createdAt
    ) {
    }

    public record DashboardData(
        long userCount,
        long productCount,
        long orderCount,
        BigDecimal paidAmount,
        long pendingOrderCount,
        long lowStockSkuCount,
        List<TrendPoint> trend,
        List<RecentOrder> recentOrders
    ) {
    }
}
