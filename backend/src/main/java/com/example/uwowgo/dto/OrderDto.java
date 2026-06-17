package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotNull;

public final class OrderDto {
    private OrderDto() {
    }

    public record CreateFromCartRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "地址ID不能为空") Long addressId,
        Long userCouponId,
        String remark
    ) {
    }

    public record UpdateStatusRequest(@NotNull(message = "订单状态不能为空") String orderStatus) {
    }

    public record CancelRequest(@NotNull(message = "用户ID不能为空") Long userId) {
    }
}
