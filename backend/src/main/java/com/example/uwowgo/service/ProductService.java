package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.ProductDto;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductSku;
import com.example.uwowgo.vo.ProductVo;
import java.util.List;

public interface ProductService {
    PageResult<ProductVo.ProductSummary> getProducts(
        String productName,
        Long categoryId,
        Long brandId,
        Long shopId,
        Integer status,
        int page,
        int size
    );

    ProductVo.ProductDetail getProductDetail(Long id, Long userId);

    Product createProduct(ProductDto.SaveRequest request);

    Product updateProduct(Long id, ProductDto.SaveRequest request);

    void deleteProduct(Long id);

    void updateProductStatus(Long id, Integer status);

    List<ProductVo.ProductSkuItem> getSkusByProduct(Long productId);

    ProductSku createSku(Long productId, ProductDto.SkuRequest request);

    ProductSku updateSku(Long skuId, ProductDto.SkuRequest request);

    void deleteSku(Long skuId);

    ProductSku updateSkuStock(Long skuId, ProductDto.StockRequest request);

    ProductSku updateSkuPrice(Long skuId, ProductDto.PriceRequest request);

    ProductSku updateSkuStatus(Long skuId, Integer status);
}
