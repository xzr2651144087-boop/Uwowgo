package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.FavoriteDto;
import com.example.uwowgo.entity.Favorite;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductSku;
import com.example.uwowgo.repository.FavoriteRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductSkuRepository;
import com.example.uwowgo.service.FavoriteService;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;

    @Override
    public List<Map<String, Object>> listByUser(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        Map<Long, Product> productMap = productRepository.findAllById(
            favorites.stream().map(Favorite::getProductId).toList()
        ).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, List<ProductSku>> skuMap = productSkuRepository.findByProductIdIn(productMap.keySet())
            .stream()
            .collect(Collectors.groupingBy(ProductSku::getProductId));

        return favorites.stream().map(favorite -> {
            Product product = productMap.get(favorite.getProductId());
            BigDecimal minPrice = skuMap.getOrDefault(favorite.getProductId(), List.of()).stream()
                .map(ProductSku::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", favorite.getId());
            row.put("productId", favorite.getProductId());
            row.put("productName", product == null ? "" : product.getProductName());
            row.put("mainImage", product == null ? "" : product.getMainImage());
            row.put("status", product == null ? 0 : product.getStatus());
            row.put("minPrice", minPrice);
            row.put("createdAt", favorite.getCreatedAt());
            return row;
        }).toList();
    }

    @Override
    @Transactional
    public void add(FavoriteDto.SaveRequest request) {
        productRepository.findById(request.productId()).orElseThrow(() -> new BusinessException("商品不存在"));
        if (favoriteRepository.findByUserIdAndProductId(request.userId(), request.productId()).isPresent()) {
            return;
        }
        favoriteRepository.save(Favorite.builder()
            .userId(request.userId())
            .productId(request.productId())
            .build());
    }

    @Override
    @Transactional
    public void remove(Long userId, Long productId) {
        favoriteRepository.deleteByUserIdAndProductId(userId, productId);
    }
}
