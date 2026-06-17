package com.example.uwowgo.repository;

import com.example.uwowgo.entity.MerchantUser;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantUserRepository extends JpaRepository<MerchantUser, Long> {
    boolean existsByShopIdAndUserIdAndStatus(Long shopId, Long userId, Integer status);

    List<MerchantUser> findByShopIdInAndStatus(Collection<Long> shopIds, Integer status);

    List<MerchantUser> findByShopIdAndStatus(Long shopId, Integer status);
}
