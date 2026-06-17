package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class PaymentDto {
    private PaymentDto() {
    }

    public record PayRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "订单ID不能为空") Long orderId,
        @NotBlank(message = "支付方式不能为空") String payMethod
    ) {
    }
}
