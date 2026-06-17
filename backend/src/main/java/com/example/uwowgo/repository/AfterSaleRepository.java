package com.example.uwowgo.repository;

import com.example.uwowgo.entity.AfterSale;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AfterSaleRepository extends JpaRepository<AfterSale, Long>, JpaSpecificationExecutor<AfterSale> {
    List<AfterSale> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AfterSale> findByOrderIdAndUserIdOrderByCreatedAtDesc(Long orderId, Long userId);

    List<AfterSale> findByOrderItemIdIn(Collection<Long> orderItemIds);

    boolean existsByOrderItemIdAndStatusIn(Long orderItemId, Collection<String> statuses);

    boolean existsByOrderIdAndStatusIn(Long orderId, Collection<String> statuses);
}
