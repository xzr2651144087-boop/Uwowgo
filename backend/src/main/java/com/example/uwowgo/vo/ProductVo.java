package com.example.uwowgo.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ProductVo {
    private ProductVo() {
    }

    public record ProductSummary(
        Long id,
        String productNo,
        String productName,
        String categoryName,
        String brandName,
        Long shopId,
        String shopName,
        String mainImage,
        Integer status,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer totalStock,
        Integer salesCount
    ) {
    }

    public record ProductImageItem(Long id, String imageUrl, Integer sortOrder, Integer isMain) {
    }

    public record ProductSpecItem(Long id, String specName, String specValue, Integer sortOrder) {
    }

    public record ProductSkuItem(
        Long id,
        String skuNo,
        String skuName,
        BigDecimal price,
        BigDecimal originalPrice,
        Integer stock,
        String specData,
        Integer status
    ) {
    }

    public record ShopBrief(
        Long id,
        String shopName,
        String shopLogo,
        String slogan,
        long followerCount,
        Boolean followed
    ) {
    }

    public record ReviewAppendItem(
        String content,
        List<String> images,
        LocalDateTime createdAt
    ) {
    }

    public record ReviewReplyItem(
        String replierName,
        String content,
        LocalDateTime createdAt
    ) {
    }

    public record ReviewItem(
        Long id,
        Long userId,
        String username,
        Integer rating,
        String content,
        List<String> images,
        ReviewAppendItem append,
        ReviewReplyItem reply,
        LocalDateTime createdAt
    ) {
    }

    public record ProductDetail(
        Long id,
        String productNo,
        String productName,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        ShopBrief shop,
        String mainImage,
        String description,
        Integer status,
        Integer salesCount,
        Boolean favorite,
        List<ProductImageItem> images,
        List<ProductSpecItem> specs,
        List<ProductSkuItem> skus,
        List<ReviewItem> reviews
    ) {
    }
}
