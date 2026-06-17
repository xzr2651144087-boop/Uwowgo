package com.example.uwowgo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class CartDto {
    private CartDto() {
    }

    public record AddRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "商品ID不能为空") Long productId,
        @NotNull(message = "SKU ID不能为空") Long skuId,
        @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量至少为1") Integer quantity
    ) {
    }

    public record UpdateQuantityRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量至少为1") Integer quantity
    ) {
    }

    public record UpdateSelectedRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "选中状态不能为空") Integer selected
    ) {
    }

    public record ClearRequest(@NotNull(message = "用户ID不能为空") Long userId) {
    }
}
