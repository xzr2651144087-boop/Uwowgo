package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ProductSku;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface ProductSkuRepository extends JpaRepository<ProductSku, Long> {
    List<ProductSku> findByProductIdOrderByIdAsc(Long productId);

    List<ProductSku> findByProductIdIn(Collection<Long> productIds);

    Optional<ProductSku> findBySkuNo(String skuNo);

    boolean existsBySkuNo(String skuNo);

    boolean existsBySkuNoAndIdNot(String skuNo, Long id);

    long countByStockLessThanEqual(Integer stock);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ProductSku s where s.id in :ids")
    List<ProductSku> findLockedByIds(@Param("ids") Collection<Long> ids);
}
