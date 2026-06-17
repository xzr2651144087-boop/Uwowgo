package com.example.uwowgo.vo;

import java.math.BigDecimal;
import java.util.List;

public final class CartVo {
    private CartVo() {
    }

    public record CartItemView(
        Long id,
        Long productId,
        String productName,
        String mainImage,
        Long skuId,
        String skuName,
        BigDecimal price,
        Integer quantity,
        Integer stock,
        Integer selected,
        BigDecimal subtotal,
        Integer productStatus,
        Integer skuStatus
    ) {
    }

    public record CartSummary(
        List<CartItemView> items,
        BigDecimal totalAmount,
        Integer selectedCount
    ) {
    }
}
