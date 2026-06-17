package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.CartDto;
import com.example.uwowgo.entity.CartItem;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductSku;
import com.example.uwowgo.repository.CartItemRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductSkuRepository;
import com.example.uwowgo.service.CartService;
import com.example.uwowgo.vo.CartVo;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;

    @Override
    public CartVo.CartSummary getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        return buildSummary(items);
    }

    @Override
    @Transactional
    public CartVo.CartSummary addToCart(CartDto.AddRequest request) {
        Product product = getProduct(request.productId());
        ProductSku sku = getSku(request.skuId());
        validateCartCandidate(product, sku, request.quantity());

        CartItem item = cartItemRepository.findByUserIdAndSkuId(request.userId(), request.skuId())
            .orElse(CartItem.builder()
                .userId(request.userId())
                .productId(request.productId())
                .skuId(request.skuId())
                .quantity(0)
                .selected(1)
                .build());

        int targetQuantity = item.getQuantity() + request.quantity();
        if (targetQuantity > sku.getStock()) {
            throw new BusinessException("库存不足");
        }
        item.setProductId(request.productId());
        item.setQuantity(targetQuantity);
        item.setSelected(1);
        cartItemRepository.save(item);
        return getCart(request.userId());
    }

    @Override
    @Transactional
    public CartVo.CartSummary updateQuantity(Long id, CartDto.UpdateQuantityRequest request) {
        CartItem item = getCartItem(id, request.userId());
        Product product = getProduct(item.getProductId());
        ProductSku sku = getSku(item.getSkuId());
        validateCartCandidate(product, sku, request.quantity());
        item.setQuantity(request.quantity());
        cartItemRepository.save(item);
        return getCart(request.userId());
    }

    @Override
    @Transactional
    public CartVo.CartSummary updateSelected(Long id, CartDto.UpdateSelectedRequest request) {
        CartItem item = getCartItem(id, request.userId());
        item.setSelected(request.selected() == null || request.selected() == 0 ? 0 : 1);
        cartItemRepository.save(item);
        return getCart(request.userId());
    }

    @Override
    @Transactional
    public void deleteItem(Long id, Long userId) {
        cartItemRepository.delete(getCartItem(id, userId));
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartVo.CartSummary buildSummary(List<CartItem> items) {
        if (items.isEmpty()) {
            return new CartVo.CartSummary(List.of(), BigDecimal.ZERO, 0);
        }

        Collection<Long> productIds = items.stream().map(CartItem::getProductId).collect(Collectors.toSet());
        Collection<Long> skuIds = items.stream().map(CartItem::getSkuId).collect(Collectors.toSet());
        Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
            .collect(Collectors.toMap(Product::getId, item -> item));
        Map<Long, ProductSku> skuMap = productSkuRepository.findAllById(skuIds).stream()
            .collect(Collectors.toMap(ProductSku::getId, item -> item));

        List<CartVo.CartItemView> viewItems = items.stream()
            .sorted(Comparator.comparing(CartItem::getUpdatedAt).reversed())
            .map(item -> {
                Product product = productMap.get(item.getProductId());
                ProductSku sku = skuMap.get(item.getSkuId());
                if (product == null || sku == null) {
                    return null;
                }
                BigDecimal subtotal = sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                return new CartVo.CartItemView(
                    item.getId(),
                    product.getId(),
                    product.getProductName(),
                    product.getMainImage(),
                    sku.getId(),
                    sku.getSkuName(),
                    sku.getPrice(),
                    item.getQuantity(),
                    sku.getStock(),
                    item.getSelected(),
                    subtotal,
                    product.getStatus(),
                    sku.getStatus()
                );
            })
            .filter(Objects::nonNull)
            .toList();

        BigDecimal totalAmount = viewItems.stream()
            .filter(item -> item.selected() == 1)
            .map(CartVo.CartItemView::subtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        int selectedCount = viewItems.stream()
            .filter(item -> item.selected() == 1)
            .map(CartVo.CartItemView::quantity)
            .reduce(0, Integer::sum);

        return new CartVo.CartSummary(viewItems, totalAmount, selectedCount);
    }

    private void validateCartCandidate(Product product, ProductSku sku, int quantity) {
        if (!Objects.equals(product.getId(), sku.getProductId())) {
            throw new BusinessException("商品与SKU不匹配");
        }
        if (product.getStatus() == null || product.getStatus() == 0) {
            throw new BusinessException("商品已下架");
        }
        if (sku.getStatus() == null || sku.getStatus() == 0) {
            throw new BusinessException("SKU已禁用");
        }
        if (sku.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }
    }

    private CartItem getCartItem(Long id, Long userId) {
        return cartItemRepository.findByIdAndUserId(id, userId).orElseThrow(() -> new BusinessException("购物车项不存在"));
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new BusinessException("商品不存在"));
    }

    private ProductSku getSku(Long id) {
        return productSkuRepository.findById(id).orElseThrow(() -> new BusinessException("SKU不存在"));
    }
}
