package com.example.uwowgo.service;

import com.example.uwowgo.dto.CouponDto;
import com.example.uwowgo.entity.Coupon;
import java.util.List;
import java.util.Map;

public interface CouponService {
    List<Coupon> list();

    Coupon create(CouponDto.SaveRequest request);

    Coupon update(Long id, CouponDto.SaveRequest request);

    void delete(Long id);

    List<Map<String, Object>> getUserCoupons(Long userId);

    void receive(Long couponId, Long userId);
}
