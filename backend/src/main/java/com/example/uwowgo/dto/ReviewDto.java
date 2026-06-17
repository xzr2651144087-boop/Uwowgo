package com.example.uwowgo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public final class ReviewDto {
    private ReviewDto() {
    }

    public record SaveRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "商品ID不能为空") Long productId,
        Long orderItemId,
        @NotNull(message = "评分不能为空")
        @Min(value = 1, message = "评分不能低于1分")
        @Max(value = 5, message = "评分不能高于5分")
        Integer rating,
        String content,
        List<String> imageUrls
    ) {
    }

    public record AppendRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        String content,
        List<String> imageUrls
    ) {
    }

    public record ReplyRequest(
        @NotBlank(message = "回复内容不能为空") String content
    ) {
    }
}
