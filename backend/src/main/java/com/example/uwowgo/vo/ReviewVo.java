package com.example.uwowgo.vo;

import java.time.LocalDateTime;
import java.util.List;

public final class ReviewVo {
    private ReviewVo() {
    }

    public record AppendItem(
        String content,
        List<String> images,
        LocalDateTime createdAt
    ) {
    }

    public record ReplyItem(
        Long replierId,
        String replierName,
        String content,
        LocalDateTime createdAt
    ) {
    }

    public record ReviewItem(
        Long id,
        Long productId,
        String productName,
        String productImage,
        Long shopId,
        String shopName,
        Long userId,
        String username,
        Integer rating,
        String content,
        List<String> images,
        AppendItem append,
        ReplyItem reply,
        LocalDateTime createdAt
    ) {
    }
}
