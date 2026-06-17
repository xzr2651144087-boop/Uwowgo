package com.example.uwowgo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class CouponDto {
    private CouponDto() {
    }

    public record SaveRequest(
        @NotBlank(message = "优惠券名称不能为空") String couponName,
        @NotBlank(message = "优惠券类型不能为空") String couponType,
        @NotNull(message = "优惠金额不能为空") @DecimalMin(value = "0.00", message = "优惠金额不能小于0") BigDecimal discountAmount,
        BigDecimal discountRate,
        @NotNull(message = "使用门槛不能为空") @DecimalMin(value = "0.00", message = "门槛金额不能小于0") BigDecimal minAmount,
        @NotNull(message = "开始时间不能为空") LocalDateTime startTime,
        @NotNull(message = "结束时间不能为空") LocalDateTime endTime,
        @NotNull(message = "总数量不能为空") @Min(value = 0, message = "总数量不能小于0") Integer totalCount,
        @NotNull(message = "状态不能为空") Integer status
    ) {
    }

    public record ReceiveRequest(@NotNull(message = "用户ID不能为空") Long userId) {
    }
}
