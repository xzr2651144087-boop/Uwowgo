package com.example.uwowgo.service.impl;

import com.example.uwowgo.repository.OrderRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductSkuRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.DashboardService;
import com.example.uwowgo.vo.DashboardVo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ProductSkuRepository productSkuRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public DashboardVo.DashboardData getDashboard() {
        List<Map<String, Object>> trendRows = jdbcTemplate.queryForList("""
            SELECT DATE(created_at) AS trend_date,
                   DATE_FORMAT(DATE(created_at), '%m-%d') AS label,
                   COUNT(*) AS order_count,
                   COALESCE(SUM(CASE WHEN payment_status = 'PAID' THEN pay_amount ELSE 0 END), 0) AS sales_amount
            FROM orders
            WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
            GROUP BY trend_date, label
            ORDER BY trend_date
            """);

        Map<String, DashboardVo.TrendPoint> trendMap = new HashMap<>();
        trendRows.forEach(row -> trendMap.put(
            String.valueOf(row.get("label")),
            new DashboardVo.TrendPoint(
                String.valueOf(row.get("label")),
                ((Number) row.get("order_count")).longValue(),
                new BigDecimal(String.valueOf(row.get("sales_amount")))
            )
        ));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        List<DashboardVo.TrendPoint> trend = java.util.stream.IntStream.rangeClosed(0, 6)
            .mapToObj(i -> LocalDate.now().minusDays(6L - i))
            .map(date -> {
                String label = date.format(formatter);
                return trendMap.getOrDefault(label, new DashboardVo.TrendPoint(label, 0L, BigDecimal.ZERO));
            })
            .toList();

        List<DashboardVo.RecentOrder> recentOrders = jdbcTemplate.query("""
            SELECT o.id, o.order_no, u.username, o.pay_amount, o.order_status, o.payment_status, o.created_at
            FROM orders o
            JOIN users u ON u.id = o.user_id
            ORDER BY o.created_at DESC
            LIMIT 5
            """, (rs, rowNum) -> new DashboardVo.RecentOrder(
            rs.getLong("id"),
            rs.getString("order_no"),
            rs.getString("username"),
            rs.getBigDecimal("pay_amount"),
            rs.getString("order_status"),
            rs.getString("payment_status"),
            rs.getTimestamp("created_at").toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        ));

        return new DashboardVo.DashboardData(
            userRepository.count(),
            productRepository.count(),
            orderRepository.count(),
            orderRepository.sumPaidAmount(),
            orderRepository.countByOrderStatus("CREATED"),
            productSkuRepository.countByStockLessThanEqual(10),
            trend,
            recentOrders
        );
    }
}
