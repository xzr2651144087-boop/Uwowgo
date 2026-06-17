package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.ReviewDto;
import com.example.uwowgo.entity.OrderEntity;
import com.example.uwowgo.entity.OrderItem;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.ProductReview;
import com.example.uwowgo.entity.ReviewAppend;
import com.example.uwowgo.entity.ReviewImage;
import com.example.uwowgo.entity.ReviewReply;
import com.example.uwowgo.entity.Shop;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.repository.MerchantUserRepository;
import com.example.uwowgo.repository.OrderItemRepository;
import com.example.uwowgo.repository.OrderRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ProductReviewRepository;
import com.example.uwowgo.repository.ReviewAppendRepository;
import com.example.uwowgo.repository.ReviewImageRepository;
import com.example.uwowgo.repository.ReviewReplyRepository;
import com.example.uwowgo.repository.ShopRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.ReviewService;
import com.example.uwowgo.vo.ReviewVo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ProductReviewRepository productReviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ReviewAppendRepository reviewAppendRepository;
    private final ReviewReplyRepository reviewReplyRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final ShopRepository shopRepository;
    private final MerchantUserRepository merchantUserRepository;

    @Override
    @Transactional
    public ReviewVo.ReviewItem create(ReviewDto.SaveRequest request) {
        getUser(request.userId());
        getProduct(request.productId());
        if (request.orderItemId() == null) {
            throw new BusinessException("评价必须关联订单商品");
        }

        OrderItem orderItem = orderItemRepository.findById(request.orderItemId())
            .orElseThrow(() -> new BusinessException("订单商品不存在"));
        if (!request.productId().equals(orderItem.getProductId())) {
            throw new BusinessException("订单商品与当前商品不匹配");
        }

        OrderEntity order = orderRepository.findById(orderItem.getOrderId())
            .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!request.userId().equals(order.getUserId())) {
            throw new BusinessException("无权评价该订单商品");
        }
        if (!List.of("RECEIVED", "COMPLETED").contains(order.getOrderStatus())) {
            throw new BusinessException("订单签收后才能评价商品");
        }
        if (productReviewRepository.existsByOrderItemId(request.orderItemId())) {
            throw new BusinessException("该商品已经评价过了");
        }

        List<String> images = normalizeImages(request.imageUrls());
        ProductReview review = productReviewRepository.save(ProductReview.builder()
            .userId(request.userId())
            .productId(request.productId())
            .orderItemId(request.orderItemId())
            .rating(request.rating())
            .content(normalizeText(request.content()))
            .imageUrls(String.join(",", images))
            .status(1)
            .build());
        saveReviewImages(review.getId(), "INITIAL", images);
        return getReviewItem(review.getId());
    }

    @Override
    @Transactional
    public ReviewVo.ReviewItem append(Long reviewId, ReviewDto.AppendRequest request) {
        ProductReview review = getReview(reviewId);
        if (!Objects.equals(review.getUserId(), request.userId())) {
            throw new BusinessException("无权追加这条评价");
        }
        if (reviewAppendRepository.findByReviewId(reviewId).isPresent()) {
            throw new BusinessException("该评价已经追加过了");
        }

        List<String> images = normalizeImages(request.imageUrls());
        String content = normalizeText(request.content());
        if (!StringUtils.hasText(content) && images.isEmpty()) {
            throw new BusinessException("追评内容和图片至少填写一项");
        }

        reviewAppendRepository.save(ReviewAppend.builder()
            .reviewId(reviewId)
            .content(content)
            .build());
        saveReviewImages(reviewId, "APPEND", images);
        return getReviewItem(reviewId);
    }

    @Override
    @Transactional
    public ReviewVo.ReviewItem reply(Long reviewId, ReviewDto.ReplyRequest request, Long operatorId, String operatorRole) {
        if (operatorId == null) {
            throw new BusinessException("请先登录后再回复评价");
        }

        ProductReview review = getReview(reviewId);
        Product product = getProduct(review.getProductId());
        User operator = getUser(operatorId);
        ensureReplyPermission(product, operatorId, operatorRole);

        ReviewReply reply = reviewReplyRepository.findByReviewId(reviewId).orElseGet(() -> ReviewReply.builder()
            .reviewId(reviewId)
            .build());
        reply.setReplierId(operatorId);
        reply.setReplierName(StringUtils.hasText(operator.getNickname()) ? operator.getNickname() : operator.getUsername());
        reply.setContent(request.content().trim());
        reviewReplyRepository.save(reply);
        return getReviewItem(reviewId);
    }

    @Override
    public List<ReviewVo.ReviewItem> getProductReviews(Long productId) {
        getProduct(productId);
        return buildReviewItems(productReviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(productId, 1));
    }

    @Override
    public List<ReviewVo.ReviewItem> getUserReviews(Long userId) {
        getUser(userId);
        return buildReviewItems(productReviewRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @Override
    public PageResult<ReviewVo.ReviewItem> getAdminReviews(Long shopId, Long productId, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);

        List<ProductReview> allReviews = productReviewRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
            .filter(review -> Objects.equals(review.getStatus(), 1))
            .toList();
        Map<Long, Product> productMap = productRepository.findAllById(
            allReviews.stream().map(ProductReview::getProductId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        List<ProductReview> matched = allReviews.stream()
            .filter(review -> productId == null || Objects.equals(review.getProductId(), productId))
            .filter(review -> {
                if (shopId == null) {
                    return true;
                }
                Product product = productMap.get(review.getProductId());
                return product != null && Objects.equals(product.getShopId(), shopId);
            })
            .toList();

        int fromIndex = Math.min((safePage - 1) * safeSize, matched.size());
        int toIndex = Math.min(fromIndex + safeSize, matched.size());
        return new PageResult<>(
            buildReviewItems(matched.subList(fromIndex, toIndex)),
            matched.size(),
            safePage,
            safeSize
        );
    }

    private ReviewVo.ReviewItem getReviewItem(Long reviewId) {
        return buildReviewItems(List.of(getReview(reviewId))).stream().findFirst()
            .orElseThrow(() -> new BusinessException("评价不存在"));
    }

    private List<ReviewVo.ReviewItem> buildReviewItems(List<ProductReview> reviews) {
        if (reviews.isEmpty()) {
            return List.of();
        }

        Map<Long, User> userMap = userRepository.findAllById(
            reviews.stream().map(ProductReview::getUserId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Long, Product> productMap = productRepository.findAllById(
            reviews.stream().map(ProductReview::getProductId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, Shop> shopMap = shopRepository.findAllById(
            productMap.values().stream().map(Product::getShopId).filter(Objects::nonNull).toList()
        ).stream().collect(Collectors.toMap(Shop::getId, Function.identity()));
        Map<Long, ReviewAppend> appendMap = reviewAppendRepository.findByReviewIdIn(
            reviews.stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.toMap(ReviewAppend::getReviewId, Function.identity()));
        Map<Long, ReviewReply> replyMap = reviewReplyRepository.findByReviewIdIn(
            reviews.stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.toMap(ReviewReply::getReviewId, Function.identity()));
        Map<Long, List<ReviewImage>> imageMap = reviewImageRepository.findByReviewIdInOrderBySortOrderAscIdAsc(
            reviews.stream().map(ProductReview::getId).toList()
        ).stream().collect(Collectors.groupingBy(ReviewImage::getReviewId));

        return reviews.stream().map(review -> {
            Product product = productMap.get(review.getProductId());
            Shop shop = product == null || product.getShopId() == null ? null : shopMap.get(product.getShopId());
            User user = userMap.get(review.getUserId());
            List<ReviewImage> images = imageMap.getOrDefault(review.getId(), List.of());

            List<String> initialImages = images.stream()
                .filter(item -> !"APPEND".equalsIgnoreCase(item.getImageStage()))
                .map(ReviewImage::getImageUrl)
                .toList();
            if (initialImages.isEmpty()) {
                initialImages = splitLegacyImages(review.getImageUrls());
            }

            ReviewAppend append = appendMap.get(review.getId());
            ReviewReply reply = replyMap.get(review.getId());

            return new ReviewVo.ReviewItem(
                review.getId(),
                review.getProductId(),
                product == null ? null : product.getProductName(),
                product == null ? null : product.getMainImage(),
                product == null ? null : product.getShopId(),
                shop == null ? null : shop.getShopName(),
                review.getUserId(),
                user == null ? "匿名用户" : (StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername()),
                review.getRating(),
                review.getContent(),
                initialImages,
                append == null ? null : new ReviewVo.AppendItem(
                    append.getContent(),
                    images.stream()
                        .filter(item -> "APPEND".equalsIgnoreCase(item.getImageStage()))
                        .map(ReviewImage::getImageUrl)
                        .toList(),
                    append.getCreatedAt()
                ),
                reply == null ? null : new ReviewVo.ReplyItem(
                    reply.getReplierId(),
                    reply.getReplierName(),
                    reply.getContent(),
                    reply.getCreatedAt()
                ),
                review.getCreatedAt()
            );
        }).toList();
    }

    private void saveReviewImages(Long reviewId, String stage, List<String> imageUrls) {
        reviewImageRepository.deleteByReviewIdAndImageStage(reviewId, stage);
        if (imageUrls.isEmpty()) {
            return;
        }

        List<ReviewImage> entities = new ArrayList<>();
        for (int index = 0; index < imageUrls.size(); index++) {
            entities.add(ReviewImage.builder()
                .reviewId(reviewId)
                .imageUrl(imageUrls.get(index))
                .imageStage(stage)
                .sortOrder(index)
                .build());
        }
        reviewImageRepository.saveAll(entities);
    }

    private List<String> normalizeImages(Collection<String> imageUrls) {
        if (imageUrls == null) {
            return List.of();
        }
        return imageUrls.stream()
            .map(this::normalizeText)
            .filter(StringUtils::hasText)
            .distinct()
            .limit(6)
            .toList();
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private List<String> splitLegacyImages(String imageUrls) {
        if (!StringUtils.hasText(imageUrls)) {
            return List.of();
        }
        return Arrays.stream(imageUrls.split(","))
            .map(String::trim)
            .filter(StringUtils::hasText)
            .toList();
    }

    private void ensureReplyPermission(Product product, Long operatorId, String operatorRole) {
        if ("ADMIN".equalsIgnoreCase(operatorRole)) {
            return;
        }
        Long shopId = product.getShopId();
        if (shopId != null && merchantUserRepository.existsByShopIdAndUserIdAndStatus(shopId, operatorId, 1)) {
            return;
        }
        throw new BusinessException("没有回复该评价的权限");
    }

    private ProductReview getReview(Long reviewId) {
        return productReviewRepository.findById(reviewId).orElseThrow(() -> new BusinessException("评价不存在"));
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId).orElseThrow(() -> new BusinessException("商品不存在"));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
