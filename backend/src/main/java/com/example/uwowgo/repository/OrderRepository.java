package com.example.uwowgo.repository;

import com.example.uwowgo.entity.OrderEntity;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {
    Optional<OrderEntity> findByOrderNo(String orderNo);

    Optional<OrderEntity> findByIdAndUserId(Long id, Long userId);

    long countByOrderStatus(String orderStatus);

    @Query("select coalesce(sum(o.payAmount), 0) from OrderEntity o where o.paymentStatus = 'PAID'")
    BigDecimal sumPaidAmount();
}
