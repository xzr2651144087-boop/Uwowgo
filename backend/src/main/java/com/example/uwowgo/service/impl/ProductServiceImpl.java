package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.NoGenerator;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.ProductDto;
import com.example.uwowgo.entity.Brand;
import com.example.uwowgo.entity.Category;
import com.example.uwowgo.entity.InventoryLog;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductImage;
import com.example.uwowgo.entity.ProductReview;
import com.example.uwowgo.entity.ProductSku;
import com.example.uwowgo.entity.ProductSpec;
import com.example.uwowgo.entity.ReviewAppend;
import com.example.uwowgo.entity.ReviewImage;
import com.example.uwowgo.entity.ReviewReply;
import com.example.uwowgo.entity.Shop;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.repository.BrandRepository;
import com.example.uwowgo.repository.CategoryRepository;
import com.example.uwowgo.repository.FavoriteRepository;
import com.example.uwowgo.repository.InventoryLogRepository;
import com.example.uwowgo.repository.ProductImageRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductReviewRepository;
import com.example.uwowgo.repository.ProductSkuRepository;
import com.example.uwowgo.repository.ProductSpecRepository;
import com.example.uwowgo.repository.ReviewAppendRepository;
import com.example.uwowgo.repository.ReviewImageRepository;
import com.example.uwowgo.repository.ReviewReplyRepository;
import com.example.uwowgo.repository.ShopFollowRepository;
import com.example.uwowgo.repository.ShopRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.OperationLogService;
import com.example.uwowgo.service.ProductService;
import com.example.uwowgo.vo.ProductVo;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ShopRepository shopRepository;
    private final ShopFollowRepository shopFollowRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductSpecRepository productSpecRepository;
    private final ProductSkuRepository productSkuRepository;
    private final ProductReviewRepository productReviewRepository;
    private final ReviewAppendRepository reviewAppendRepository;
    private final ReviewReplyRepository reviewReplyRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final OperationLogService operationLogService;

    @Override
    public PageResult<ProductVo.ProductSummary> getProducts(
        String productName,
        Long categoryId,
        Long brandId,
        Long shopId,
        Integer status,
        int page,
        int size
    ) {
        Specification<Product> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(productName)) {
                predicates.add(cb.like(root.get("productName"), "%" + productName.trim() + "%"));
            }
            if (categoryId != null) {
                predicates.add(root.get("categoryId").in(resolveCategoryIds(categoryId)));
            }
            if (brandId != null) {
                predicates.add(cb.equal(root.get("brandId"), brandId));
            }
            if (shopId != null) {
                predicates.add(cb.equal(root.get("shopId"), shopId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<Product> productPage = productRepository.findAll(
            specification,
            PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "updatedAt"))
        );

        List<Product> products = productPage.getContent();
        List<Long> productIds = products.stream().map(Product::getId).toList();
        Map<Long, Category> categoryMap = categoryRepository.findAllById(
            products.stream().map(Product::getCategoryId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(Category::getId, item -> item));
        Map<Long, Brand> brandMap = brandRepository.findAllById(
            products.stream().map(Product::getBrandId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(Brand::getId, item -> item));
        Map<Long, Shop> shopMap = shopRepository.findAllById(
            products.stream().map(Product::getShopId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(Shop::getId, item -> item));
        Map<Long, List<ProductSku>> skuMap = productSkuRepository.findByProductIdIn(productIds)
            .stream()
            .collect(Collectors.groupingBy(ProductSku::getProductId));

        List<ProductVo.ProductSummary> records = products.stream()
            .map(product -> buildSummary(product, categoryMap, brandMap, shopMap, skuMap))
            .toList();

        return new PageResult<>(records, productPage.getTotalElements(), Math.max(page, 1), size);
    }

    @Override
    public ProductVo.ProductDetail getProductDetail(Long id, Long userId) {
        Product product = getProduct(id);
        Category category = product.getCategoryId() == null ? null : categoryRepository.findById(product.getCategoryId()).orElse(null);
        Brand brand = product.getBrandId() == null ? null : brandRepository.findById(product.getBrandId()).orElse(null);
        Shop shop = product.getShopId() == null ? null : shopRepository.findById(product.getShopId()).orElse(null);
        List<ProductImage> images = productImageRepository.findByProductIdOrderBySortOrderAscIdAsc(id);
        List<ProductSpec> specs = productSpecRepository.findByProductIdOrderBySortOrderAscIdAsc(id);
        List<ProductSku> skus = productSkuRepository.findByProductIdOrderByIdAsc(id);
        List<ProductReview> reviews = productReviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(id, 1);
        boolean favorite = userId != null && favoriteRepository.findByUserIdAndProductId(userId, id).isPresent();
        boolean followedShop = userId != null && shop != null && shopFollowRepository.findByShopIdAndUserId(shop.getId(), userId).isPresent();
        long followerCount = shop == null ? 0 : shopFollowRepository.countByShopId(shop.getId());
        Map<Long, String> userNameMap = userRepository.findAllById(
            reviews.stream().map(ProductReview::getUserId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(User::getId, User::getUsername));
        Map<Long, ReviewAppend> appendMap = reviewAppendRepository.findByReviewIdIn(
            reviews.stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.toMap(ReviewAppend::getReviewId, item -> item));
        Map<Long, ReviewReply> replyMap = reviewReplyRepository.findByReviewIdIn(
            reviews.stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.toMap(ReviewReply::getReviewId, item -> item));
        Map<Long, List<ReviewImage>> reviewImageMap = reviewImageRepository.findByReviewIdInOrderBySortOrderAscIdAsc(
            reviews.stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.groupingBy(ReviewImage::getReviewId));

        return new ProductVo.ProductDetail(
            product.getId(),
            product.getProductNo(),
            product.getProductName(),
            product.getCategoryId(),
            category == null ? null : category.getCategoryName(),
            product.getBrandId(),
            brand == null ? null : brand.getBrandName(),
            shop == null ? null : new ProductVo.ShopBrief(
                shop.getId(),
                shop.getShopName(),
                shop.getShopLogo(),
                shop.getSlogan(),
                followerCount,
                followedShop
            ),
            product.getMainImage(),
            product.getDescription(),
            product.getStatus(),
            product.getSalesCount(),
            favorite,
            images.stream().map(item -> new ProductVo.ProductImageItem(item.getId(), item.getImageUrl(), item.getSortOrder(), item.getIsMain())).toList(),
            specs.stream().map(item -> new ProductVo.ProductSpecItem(item.getId(), item.getSpecName(), item.getSpecValue(), item.getSortOrder())).toList(),
            skus.stream().map(this::toSkuVo).toList(),
            buildReviewItems(reviews, userNameMap, appendMap, replyMap, reviewImageMap)
        );
    }

    @Override
    @Transactional
    public Product createProduct(ProductDto.SaveRequest request) {
        validateAssociations(request.categoryId(), request.brandId(), request.shopId());
        String productNo = StringUtils.hasText(request.productNo()) ? request.productNo().trim() : NoGenerator.generate("SPU");
        if (productRepository.existsByProductNo(productNo)) {
            throw new BusinessException("商品编号已存在");
        }

        Product product = productRepository.save(Product.builder()
            .productNo(productNo)
            .productName(request.productName())
            .categoryId(request.categoryId())
            .brandId(request.brandId())
            .shopId(resolveShopId(request.shopId()))
            .mainImage(resolveMainImage(request.mainImage(), request.images()))
            .description(request.description())
            .status(request.status())
            .salesCount(0)
            .build());

        syncImages(product.getId(), request.images());
        syncSpecs(product.getId(), request.specs());
        upsertSkus(product.getId(), request.skus());
        operationLogService.log("商品管理", "新增", "新增商品：" + product.getProductName());
        return product;
    }

    @Override
    @Transactional
    public Product updateProduct(Long id, ProductDto.SaveRequest request) {
        Product product = getProduct(id);
        validateAssociations(request.categoryId(), request.brandId(), request.shopId());
        if (StringUtils.hasText(request.productNo())
            && !request.productNo().trim().equals(product.getProductNo())
            && productRepository.existsByProductNoAndIdNot(request.productNo().trim(), id)) {
            throw new BusinessException("商品编号已存在");
        }

        if (StringUtils.hasText(request.productNo())) {
            product.setProductNo(request.productNo().trim());
        }
        product.setProductName(request.productName());
        product.setCategoryId(request.categoryId());
        product.setBrandId(request.brandId());
        product.setShopId(resolveShopId(request.shopId()));
        product.setMainImage(resolveMainImage(request.mainImage(), request.images()));
        product.setDescription(request.description());
        product.setStatus(request.status());
        Product saved = productRepository.save(product);

        if (request.images() != null) {
            syncImages(id, request.images());
        }
        if (request.specs() != null) {
            syncSpecs(id, request.specs());
        }
        if (request.skus() != null) {
            upsertSkus(id, request.skus());
        }
        return saved;
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProduct(id);
        try {
            productImageRepository.deleteByProductId(id);
            productSpecRepository.deleteByProductId(id);
            productRepository.delete(product);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("该商品已有订单关联，无法删除");
        }
    }

    @Override
    @Transactional
    public void updateProductStatus(Long id, Integer status) {
        Product product = getProduct(id);
        product.setStatus(status);
        productRepository.save(product);
    }

    @Override
    public List<ProductVo.ProductSkuItem> getSkusByProduct(Long productId) {
        getProduct(productId);
        return productSkuRepository.findByProductIdOrderByIdAsc(productId)
            .stream()
            .map(this::toSkuVo)
            .toList();
    }

    @Override
    @Transactional
    public ProductSku createSku(Long productId, ProductDto.SkuRequest request) {
        getProduct(productId);
        ProductSku sku = buildSkuEntity(ProductSku.builder().productId(productId).build(), request, true);
        return productSkuRepository.save(sku);
    }

    @Override
    @Transactional
    public ProductSku updateSku(Long skuId, ProductDto.SkuRequest request) {
        ProductSku sku = getSku(skuId);
        int beforeStock = sku.getStock();
        buildSkuEntity(sku, request, false);
        ProductSku saved = productSkuRepository.save(sku);
        if (beforeStock != saved.getStock()) {
            inventoryLogRepository.save(InventoryLog.builder()
                .skuId(saved.getId())
                .changeType("MANUAL_ADJUST")
                .changeQuantity(saved.getStock() - beforeStock)
                .beforeStock(beforeStock)
                .afterStock(saved.getStock())
                .remark("后台通过SKU编辑调整库存")
                .build());
        }
        return saved;
    }

    @Override
    @Transactional
    public void deleteSku(Long skuId) {
        getSku(skuId);
        try {
            productSkuRepository.deleteById(skuId);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("该SKU已有订单关联，无法删除");
        }
    }

    @Override
    @Transactional
    public ProductSku updateSkuStock(Long skuId, ProductDto.StockRequest request) {
        ProductSku sku = getSku(skuId);
        int beforeStock = sku.getStock();
        sku.setStock(request.stock());
        ProductSku saved = productSkuRepository.save(sku);
        inventoryLogRepository.save(InventoryLog.builder()
            .skuId(saved.getId())
            .changeType("MANUAL_ADJUST")
            .changeQuantity(request.stock() - beforeStock)
            .beforeStock(beforeStock)
            .afterStock(request.stock())
            .remark(StringUtils.hasText(request.remark()) ? request.remark() : "后台手动调整库存")
            .build());
        return saved;
    }

    @Override
    @Transactional
    public ProductSku updateSkuPrice(Long skuId, ProductDto.PriceRequest request) {
        ProductSku sku = getSku(skuId);
        sku.setPrice(request.price().setScale(2, RoundingMode.HALF_UP));
        sku.setOriginalPrice(request.originalPrice().setScale(2, RoundingMode.HALF_UP));
        return productSkuRepository.save(sku);
    }

    @Override
    @Transactional
    public ProductSku updateSkuStatus(Long skuId, Integer status) {
        ProductSku sku = getSku(skuId);
        sku.setStatus(status);
        return productSkuRepository.save(sku);
    }

    private ProductVo.ProductSummary buildSummary(
        Product product,
        Map<Long, Category> categoryMap,
        Map<Long, Brand> brandMap,
        Map<Long, Shop> shopMap,
        Map<Long, List<ProductSku>> skuMap
    ) {
        List<ProductSku> skus = skuMap.getOrDefault(product.getId(), List.of());
        BigDecimal minPrice = skus.stream().map(ProductSku::getPrice).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal maxPrice = skus.stream().map(ProductSku::getPrice).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        int totalStock = skus.stream().map(ProductSku::getStock).filter(Objects::nonNull).reduce(0, Integer::sum);
        Shop shop = shopMap.get(product.getShopId());
        return new ProductVo.ProductSummary(
            product.getId(),
            product.getProductNo(),
            product.getProductName(),
            categoryMap.containsKey(product.getCategoryId()) ? categoryMap.get(product.getCategoryId()).getCategoryName() : null,
            brandMap.containsKey(product.getBrandId()) ? brandMap.get(product.getBrandId()).getBrandName() : null,
            product.getShopId(),
            shop == null ? null : shop.getShopName(),
            product.getMainImage(),
            product.getStatus(),
            minPrice,
            maxPrice,
            totalStock,
            product.getSalesCount()
        );
    }

    private List<ProductVo.ReviewItem> buildReviewItems(
        List<ProductReview> reviews,
        Map<Long, String> userNameMap,
        Map<Long, ReviewAppend> appendMap,
        Map<Long, ReviewReply> replyMap,
        Map<Long, List<ReviewImage>> reviewImageMap
    ) {
        return reviews.stream().map(review -> {
            List<ReviewImage> images = reviewImageMap.getOrDefault(review.getId(), List.of());
            List<String> initialImages = images.stream()
                .filter(item -> !"APPEND".equalsIgnoreCase(item.getImageStage()))
                .map(ReviewImage::getImageUrl)
                .toList();
            if (initialImages.isEmpty()) {
                initialImages = splitLegacyImages(review.getImageUrls());
            }

            ReviewAppend append = appendMap.get(review.getId());
            ProductVo.ReviewAppendItem appendItem = append == null ? null : new ProductVo.ReviewAppendItem(
                append.getContent(),
                images.stream()
                    .filter(item -> "APPEND".equalsIgnoreCase(item.getImageStage()))
                    .map(ReviewImage::getImageUrl)
                    .toList(),
                append.getCreatedAt()
            );
            ReviewReply reply = replyMap.get(review.getId());

            return new ProductVo.ReviewItem(
                review.getId(),
                review.getUserId(),
                userNameMap.getOrDefault(review.getUserId(), "匿名用户"),
                review.getRating(),
                review.getContent(),
                initialImages,
                appendItem,
                reply == null ? null : new ProductVo.ReviewReplyItem(
                    reply.getReplierName(),
                    reply.getContent(),
                    reply.getCreatedAt()
                ),
                review.getCreatedAt()
            );
        }).toList();
    }

    private List<String> splitLegacyImages(String imageUrls) {
        if (!StringUtils.hasText(imageUrls)) {
            return List.of();
        }
        return List.of(imageUrls.split("[,\\n]"))
            .stream()
            .map(String::trim)
            .filter(StringUtils::hasText)
            .toList();
    }

    private ProductSku buildSkuEntity(ProductSku sku, ProductDto.SkuRequest request, boolean createMode) {
        if (StringUtils.hasText(request.skuNo())) {
            String skuNo = request.skuNo().trim();
            boolean exists = createMode
                ? productSkuRepository.existsBySkuNo(skuNo)
                : productSkuRepository.existsBySkuNoAndIdNot(skuNo, sku.getId());
            if (exists) {
                throw new BusinessException("SKU编号已存在");
            }
            sku.setSkuNo(skuNo);
        } else if (createMode && !StringUtils.hasText(sku.getSkuNo())) {
            sku.setSkuNo(NoGenerator.generate("SKU"));
        }

        sku.setSkuName(request.skuName());
        sku.setPrice(request.price().setScale(2, RoundingMode.HALF_UP));
        sku.setOriginalPrice(request.originalPrice().setScale(2, RoundingMode.HALF_UP));
        sku.setStock(request.stock());
        sku.setSpecData(request.specData());
        sku.setStatus(request.status());
        return sku;
    }

    private void validateAssociations(Long categoryId, Long brandId, Long shopId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new BusinessException("商品分类不存在");
        }
        if (brandId != null && !brandRepository.existsById(brandId)) {
            throw new BusinessException("商品品牌不存在");
        }
        if (shopId != null && !shopRepository.existsById(shopId)) {
            throw new BusinessException("店铺不存在");
        }
    }

    private Long resolveShopId(Long shopId) {
        if (shopId != null) {
            return shopId;
        }
        return shopRepository.findAll().stream().findFirst().map(Shop::getId)
            .orElseThrow(() -> new BusinessException("请先创建店铺"));
    }

    private List<Long> resolveCategoryIds(Long categoryId) {
        List<Category> categories = categoryRepository.findAllByOrderBySortOrderAscIdAsc();
        Map<Long, List<Long>> childrenMap = categories.stream()
            .filter(category -> category.getParentId() != null)
            .collect(Collectors.groupingBy(Category::getParentId, Collectors.mapping(Category::getId, Collectors.toList())));

        List<Long> ids = new ArrayList<>();
        collectCategoryIds(categoryId, childrenMap, ids);
        return ids;
    }

    private void collectCategoryIds(Long categoryId, Map<Long, List<Long>> childrenMap, List<Long> ids) {
        ids.add(categoryId);
        for (Long childId : childrenMap.getOrDefault(categoryId, List.of())) {
            collectCategoryIds(childId, childrenMap, ids);
        }
    }

    private void syncImages(Long productId, List<ProductDto.ImageRequest> images) {
        productImageRepository.deleteByProductId(productId);
        if (images == null || images.isEmpty()) {
            return;
        }
        List<ProductImage> entities = images.stream()
            .filter(item -> StringUtils.hasText(item.imageUrl()))
            .map(item -> ProductImage.builder()
                .productId(productId)
                .imageUrl(item.imageUrl())
                .sortOrder(item.sortOrder() == null ? 0 : item.sortOrder())
                .isMain(item.isMain() == null ? 0 : item.isMain())
                .build())
            .toList();
        productImageRepository.saveAll(entities);
    }

    private void syncSpecs(Long productId, List<ProductDto.SpecRequest> specs) {
        productSpecRepository.deleteByProductId(productId);
        if (specs == null || specs.isEmpty()) {
            return;
        }
        List<ProductSpec> entities = specs.stream()
            .filter(item -> StringUtils.hasText(item.specName()) && StringUtils.hasText(item.specValue()))
            .map(item -> ProductSpec.builder()
                .productId(productId)
                .specName(item.specName())
                .specValue(item.specValue())
                .sortOrder(item.sortOrder() == null ? 0 : item.sortOrder())
                .build())
            .toList();
        productSpecRepository.saveAll(entities);
    }

    private void upsertSkus(Long productId, List<ProductDto.SkuRequest> skuRequests) {
        if (skuRequests == null || skuRequests.isEmpty()) {
            return;
        }
        List<ProductSku> saveList = new ArrayList<>();
        for (ProductDto.SkuRequest request : skuRequests) {
            ProductSku sku;
            boolean createMode = request.id() == null;
            if (createMode) {
                sku = ProductSku.builder().productId(productId).build();
            } else {
                sku = getSku(request.id());
                if (!Objects.equals(sku.getProductId(), productId)) {
                    throw new BusinessException("SKU与商品不匹配");
                }
            }
            saveList.add(buildSkuEntity(sku, request, createMode));
        }
        productSkuRepository.saveAll(saveList);
    }

    private String resolveMainImage(String requestMainImage, List<ProductDto.ImageRequest> images) {
        if (StringUtils.hasText(requestMainImage)) {
            return requestMainImage;
        }
        if (images != null) {
            return images.stream()
                .filter(item -> StringUtils.hasText(item.imageUrl()) && Integer.valueOf(1).equals(item.isMain()))
                .map(ProductDto.ImageRequest::imageUrl)
                .findFirst()
                .orElseGet(() -> images.stream()
                    .filter(item -> StringUtils.hasText(item.imageUrl()))
                    .map(ProductDto.ImageRequest::imageUrl)
                    .findFirst()
                    .orElse(null));
        }
        return null;
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new BusinessException("商品不存在"));
    }

    private ProductSku getSku(Long id) {
        return productSkuRepository.findById(id).orElseThrow(() -> new BusinessException("SKU不存在"));
    }

    private ProductVo.ProductSkuItem toSkuVo(ProductSku sku) {
        return new ProductVo.ProductSkuItem(
            sku.getId(),
            sku.getSkuNo(),
            sku.getSkuName(),
            sku.getPrice(),
            sku.getOriginalPrice(),
            sku.getStock(),
            sku.getSpecData(),
            sku.getStatus()
        );
    }
}
