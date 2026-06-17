package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class CategoryDto {
    private CategoryDto() {
    }

    public record SaveRequest(
        Long parentId,
        @NotBlank(message = "分类名称不能为空") String categoryName,
        @NotNull(message = "排序值不能为空") Integer sortOrder,
        @NotNull(message = "状态不能为空") Integer status
    ) {
    }
}
