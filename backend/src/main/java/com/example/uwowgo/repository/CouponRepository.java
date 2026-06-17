package com.example.uwowgo.repository;

import com.example.uwowgo.entity.Coupon;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CouponRepository extends JpaRepository<Coupon, Long>, JpaSpecificationExecutor<Coupon> {
    List<Coupon> findAllByOrderByCreatedAtDesc();
}
