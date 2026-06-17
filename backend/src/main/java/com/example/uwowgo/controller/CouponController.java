package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.CouponDto;
import com.example.uwowgo.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupons")
public class CouponController {
    private final CouponService couponService;

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(couponService.list());
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<?> userCoupons(@PathVariable Long userId) {
        return ApiResponse.success(couponService.getUserCoupons(userId));
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody CouponDto.SaveRequest request) {
        return ApiResponse.success(couponService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody CouponDto.SaveRequest request) {
        return ApiResponse.success(couponService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/receive")
    public ApiResponse<?> receive(@PathVariable Long id, @RequestParam Long userId) {
        couponService.receive(id, userId);
        return ApiResponse.success();
    }
}
