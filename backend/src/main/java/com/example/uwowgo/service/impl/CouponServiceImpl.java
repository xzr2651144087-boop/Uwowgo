package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.CouponDto;
import com.example.uwowgo.entity.Coupon;
import com.example.uwowgo.entity.UserCoupon;
import com.example.uwowgo.repository.CouponRepository;
import com.example.uwowgo.repository.UserCouponRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.CouponService;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {
    private final CouponRepository couponRepository;
    private final UserCouponRepository userCouponRepository;
    private final UserRepository userRepository;

    @Override
    public List<Coupon> list() {
        return couponRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public Coupon create(CouponDto.SaveRequest request) {
        validateCouponTime(request.startTime(), request.endTime());
        return couponRepository.save(Coupon.builder()
            .couponName(request.couponName())
            .couponType(request.couponType())
            .discountAmount(request.discountAmount())
            .discountRate(request.discountRate())
            .minAmount(request.minAmount())
            .startTime(request.startTime())
            .endTime(request.endTime())
            .totalCount(request.totalCount())
            .receivedCount(0)
            .status(request.status())
            .build());
    }

    @Override
    @Transactional
    public Coupon update(Long id, CouponDto.SaveRequest request) {
        validateCouponTime(request.startTime(), request.endTime());
        Coupon coupon = getCoupon(id);
        coupon.setCouponName(request.couponName());
        coupon.setCouponType(request.couponType());
        coupon.setDiscountAmount(request.discountAmount());
        coupon.setDiscountRate(request.discountRate());
        coupon.setMinAmount(request.minAmount());
        coupon.setStartTime(request.startTime());
        coupon.setEndTime(request.endTime());
        coupon.setTotalCount(request.totalCount());
        coupon.setStatus(request.status());
        return couponRepository.save(coupon);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        couponRepository.delete(getCoupon(id));
    }

    @Override
    public List<Map<String, Object>> getUserCoupons(Long userId) {
        List<UserCoupon> userCoupons = userCouponRepository.findByUserIdOrderByReceivedAtDesc(userId);
        Map<Long, Coupon> couponMap = couponRepository.findAllById(
            userCoupons.stream().map(UserCoupon::getCouponId).toList()
        ).stream().collect(Collectors.toMap(Coupon::getId, Function.identity()));

        return userCoupons.stream().map(userCoupon -> {
            Coupon coupon = couponMap.get(userCoupon.getCouponId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", userCoupon.getId());
            row.put("couponId", userCoupon.getCouponId());
            row.put("couponName", coupon == null ? "" : coupon.getCouponName());
            row.put("couponType", coupon == null ? "" : coupon.getCouponType());
            row.put("discountAmount", coupon == null ? null : coupon.getDiscountAmount());
            row.put("discountRate", coupon == null ? null : coupon.getDiscountRate());
            row.put("minAmount", coupon == null ? null : coupon.getMinAmount());
            row.put("status", userCoupon.getStatus());
            row.put("receivedAt", userCoupon.getReceivedAt());
            row.put("usedAt", userCoupon.getUsedAt());
            row.put("startTime", coupon == null ? null : coupon.getStartTime());
            row.put("endTime", coupon == null ? null : coupon.getEndTime());
            return row;
        }).toList();
    }

    @Override
    @Transactional
    public void receive(Long couponId, Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
        Coupon coupon = getCoupon(couponId);
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStatus() == null || coupon.getStatus() == 0) {
            throw new BusinessException("优惠券已停用");
        }
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BusinessException("当前不在领取时间内");
        }
        if (coupon.getReceivedCount() >= coupon.getTotalCount()) {
            throw new BusinessException("优惠券已领完");
        }
        userCouponRepository.save(UserCoupon.builder()
            .userId(userId)
            .couponId(couponId)
            .status("UNUSED")
            .build());
        coupon.setReceivedCount(coupon.getReceivedCount() + 1);
        couponRepository.save(coupon);
    }

    private Coupon getCoupon(Long id) {
        return couponRepository.findById(id).orElseThrow(() -> new BusinessException("优惠券不存在"));
    }

    private void validateCouponTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (endTime.isBefore(startTime)) {
            throw new BusinessException("结束时间不能早于开始时间");
        }
    }
}
