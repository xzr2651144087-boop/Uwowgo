package com.example.uwowgo.repository;

import com.example.uwowgo.entity.Product;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    boolean existsByProductNo(String productNo);

    boolean existsByProductNoAndIdNot(String productNo, Long id);

    List<Product> findByShopIdIn(Collection<Long> shopIds);

    long countByShopIdAndStatus(Long shopId, Integer status);
}
