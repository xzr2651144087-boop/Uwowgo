package com.example.uwowgo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class AfterSaleDto {
    private AfterSaleDto() {
    }

    public record SaveRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "订单ID不能为空") Long orderId,
        Long orderItemId,
        @NotBlank(message = "售后类型不能为空") String serviceType,
        @NotBlank(message = "售后原因不能为空") String reason,
        @NotNull(message = "退款金额不能为空") @DecimalMin(value = "0.00", message = "退款金额不能小于0") BigDecimal refundAmount
    ) {
    }

    public record HandleRequest(@NotBlank(message = "处理状态不能为空") String status) {
    }
}
