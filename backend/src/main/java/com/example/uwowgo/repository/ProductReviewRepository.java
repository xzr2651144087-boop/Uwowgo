package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ProductReview;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    List<ProductReview> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, Integer status);

    List<ProductReview> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<ProductReview> findByOrderItemIdIn(Collection<Long> orderItemIds);

    boolean existsByOrderItemId(Long orderItemId);
}
