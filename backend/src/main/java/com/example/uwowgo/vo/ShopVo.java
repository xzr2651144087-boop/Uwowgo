package com.example.uwowgo.vo;

import java.time.LocalDateTime;
import java.util.List;

public final class ShopVo {
    private ShopVo() {
    }

    public record MerchantItem(
        Long userId,
        String username,
        String nickname,
        String roleInShop
    ) {
    }

    public record ShopSummary(
        Long id,
        String shopName,
        String shopLogo,
        String slogan,
        String description,
        Integer status,
        long productCount,
        long followerCount,
        Boolean followed
    ) {
    }

    public record ShopDetail(
        Long id,
        String shopName,
        String shopLogo,
        String slogan,
        String description,
        Integer status,
        long productCount,
        long followerCount,
        Boolean followed,
        LocalDateTime createdAt,
        List<MerchantItem> merchants
    ) {
    }
}
