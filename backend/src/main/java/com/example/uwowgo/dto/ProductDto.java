package com.example.uwowgo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public final class ProductDto {
    private ProductDto() {
    }

    public record ImageRequest(
        String imageUrl,
        Integer sortOrder,
        Integer isMain
    ) {
    }

    public record SpecRequest(
        String specName,
        String specValue,
        Integer sortOrder
    ) {
    }

    public record SkuRequest(
        Long id,
        String skuNo,
        @NotBlank(message = "SKU名称不能为空") String skuName,
        @NotNull(message = "销售价不能为空") @DecimalMin(value = "0.00", message = "销售价不能小于0") BigDecimal price,
        @NotNull(message = "原价不能为空") @DecimalMin(value = "0.00", message = "原价不能小于0") BigDecimal originalPrice,
        @NotNull(message = "库存不能为空") @Min(value = 0, message = "库存不能小于0") Integer stock,
        String specData,
        @NotNull(message = "SKU状态不能为空") Integer status
    ) {
    }

    public record SaveRequest(
        String productNo,
        @NotBlank(message = "商品名称不能为空") String productName,
        @NotNull(message = "分类不能为空") Long categoryId,
        Long brandId,
        Long shopId,
        String mainImage,
        String description,
        @NotNull(message = "商品状态不能为空") Integer status,
        List<@Valid ImageRequest> images,
        List<@Valid SpecRequest> specs,
        List<@Valid SkuRequest> skus
    ) {
    }

    public record StatusRequest(@NotNull(message = "状态不能为空") Integer status) {
    }

    public record StockRequest(
        @NotNull(message = "库存不能为空") @Min(value = 0, message = "库存不能小于0") Integer stock,
        String remark
    ) {
    }

    public record PriceRequest(
        @NotNull(message = "价格不能为空") @DecimalMin(value = "0.00", message = "价格不能小于0") BigDecimal price,
        @NotNull(message = "原价不能为空") @DecimalMin(value = "0.00", message = "原价不能小于0") BigDecimal originalPrice
    ) {
    }
}
