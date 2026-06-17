package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.ProductDto;
import com.example.uwowgo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ApiResponse<?> list(
        @RequestParam(required = false) String productName,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) Long brandId,
        @RequestParam(required = false) Long shopId,
        @RequestParam(required = false) Integer status,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(productService.getProducts(productName, categoryId, brandId, shopId, status, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<?> detail(
        @PathVariable Long id,
        @RequestHeader(value = "X-User-Id", required = false) Long userId
    ) {
        return ApiResponse.success(productService.getProductDetail(id, userId));
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody ProductDto.SaveRequest request) {
        return ApiResponse.success(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody ProductDto.SaveRequest request) {
        return ApiResponse.success(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/status")
    public ApiResponse<?> updateStatus(@PathVariable Long id, @Valid @RequestBody ProductDto.StatusRequest request) {
        productService.updateProductStatus(id, request.status());
        return ApiResponse.success();
    }

    @GetMapping("/{id}/skus")
    public ApiResponse<?> getSkus(@PathVariable Long id) {
        return ApiResponse.success(productService.getSkusByProduct(id));
    }

    @PostMapping("/{id}/skus")
    public ApiResponse<?> createSku(@PathVariable Long id, @Valid @RequestBody ProductDto.SkuRequest request) {
        return ApiResponse.success(productService.createSku(id, request));
    }

    @PutMapping("/skus/{skuId}")
    public ApiResponse<?> updateSku(@PathVariable Long skuId, @Valid @RequestBody ProductDto.SkuRequest request) {
        return ApiResponse.success(productService.updateSku(skuId, request));
    }

    @DeleteMapping("/skus/{skuId}")
    public ApiResponse<?> deleteSku(@PathVariable Long skuId) {
        productService.deleteSku(skuId);
        return ApiResponse.success();
    }

    @PutMapping("/skus/{skuId}/stock")
    public ApiResponse<?> updateSkuStock(@PathVariable Long skuId, @Valid @RequestBody ProductDto.StockRequest request) {
        return ApiResponse.success(productService.updateSkuStock(skuId, request));
    }

    @PutMapping("/skus/{skuId}/price")
    public ApiResponse<?> updateSkuPrice(@PathVariable Long skuId, @Valid @RequestBody ProductDto.PriceRequest request) {
        return ApiResponse.success(productService.updateSkuPrice(skuId, request));
    }

    @PutMapping("/skus/{skuId}/status")
    public ApiResponse<?> updateSkuStatus(@PathVariable Long skuId, @Valid @RequestBody ProductDto.StatusRequest request) {
        return ApiResponse.success(productService.updateSkuStatus(skuId, request.status()));
    }
}
