package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.entity.BrowsingHistory;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductSku;
import com.example.uwowgo.repository.BrowsingHistoryRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductSkuRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.BrowsingHistoryService;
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
public class BrowsingHistoryServiceImpl implements BrowsingHistoryService {
    private final BrowsingHistoryRepository browsingHistoryRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void record(Long userId, Long productId) {
        userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
        productRepository.findById(productId).orElseThrow(() -> new BusinessException("商品不存在"));

        BrowsingHistory history = browsingHistoryRepository.findByUserIdAndProductId(userId, productId)
            .orElseGet(() -> BrowsingHistory.builder()
                .userId(userId)
                .productId(productId)
                .viewCount(0)
                .build());
        history.setViewCount((history.getViewCount() == null ? 0 : history.getViewCount()) + 1);
        browsingHistoryRepository.save(history);
    }

    @Override
    public List<Map<String, Object>> listByUser(Long userId, Integer size) {
        List<BrowsingHistory> histories = browsingHistoryRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        if (size != null && size > 0 && histories.size() > size) {
            histories = histories.subList(0, size);
        }
        Map<Long, Product> productMap = productRepository.findAllById(
            histories.stream().map(BrowsingHistory::getProductId).toList()
        ).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, List<ProductSku>> skuMap = productSkuRepository.findByProductIdIn(productMap.keySet())
            .stream()
            .collect(Collectors.groupingBy(ProductSku::getProductId));

        return histories.stream().map(history -> {
            Product product = productMap.get(history.getProductId());
            BigDecimal minPrice = skuMap.getOrDefault(history.getProductId(), List.of()).stream()
                .map(ProductSku::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", history.getId());
            row.put("productId", history.getProductId());
            row.put("productName", product == null ? "" : product.getProductName());
            row.put("productNo", product == null ? "" : product.getProductNo());
            row.put("mainImage", product == null ? "" : product.getMainImage());
            row.put("status", product == null ? 0 : product.getStatus());
            row.put("minPrice", minPrice);
            row.put("viewCount", history.getViewCount());
            row.put("updatedAt", history.getUpdatedAt());
            return row;
        }).toList();
    }

    @Override
    @Transactional
    public void remove(Long userId, Long productId) {
        browsingHistoryRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    @Transactional
    public void clear(Long userId) {
        browsingHistoryRepository.deleteByUserId(userId);
    }
}
