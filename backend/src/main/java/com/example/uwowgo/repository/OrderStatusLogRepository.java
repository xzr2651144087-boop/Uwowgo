package com.example.uwowgo.repository;

import com.example.uwowgo.entity.OrderStatusLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusLogRepository extends JpaRepository<OrderStatusLog, Long> {
    List<OrderStatusLog> findByOrderIdOrderByCreatedAtAsc(Long orderId);
}
