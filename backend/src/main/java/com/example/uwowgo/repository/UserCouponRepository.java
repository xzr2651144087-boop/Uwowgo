package com.example.uwowgo.repository;

import com.example.uwowgo.entity.UserCoupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {
    List<UserCoupon> findByUserIdOrderByReceivedAtDesc(Long userId);

    Optional<UserCoupon> findByIdAndUserId(Long id, Long userId);

    Optional<UserCoupon> findByOrderId(Long orderId);
}
