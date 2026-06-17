package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ShopFollow;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopFollowRepository extends JpaRepository<ShopFollow, Long> {
    Optional<ShopFollow> findByShopIdAndUserId(Long shopId, Long userId);

    List<ShopFollow> findByShopIdIn(Collection<Long> shopIds);

    List<ShopFollow> findByUserIdAndShopIdIn(Long userId, Collection<Long> shopIds);

    List<ShopFollow> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByShopId(Long shopId);
}
