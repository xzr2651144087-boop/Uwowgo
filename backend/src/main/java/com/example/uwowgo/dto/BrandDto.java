package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class BrandDto {
    private BrandDto() {
    }

    public record SaveRequest(
        @NotBlank(message = "品牌名称不能为空") String brandName,
        String logoUrl,
        String description,
        @NotNull(message = "状态不能为空") Integer status
    ) {
    }
}
