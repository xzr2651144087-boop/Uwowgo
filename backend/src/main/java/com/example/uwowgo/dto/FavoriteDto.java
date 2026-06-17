package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotNull;

public final class FavoriteDto {
    private FavoriteDto() {
    }

    public record SaveRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "商品ID不能为空") Long productId
    ) {
    }
}
