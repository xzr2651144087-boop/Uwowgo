package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.entity.MerchantUser;
import com.example.uwowgo.entity.Product;
import com.example.uwowgo.entity.Shop;
import com.example.uwowgo.entity.ShopFollow;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.repository.MerchantUserRepository;
import com.example.uwowgo.repository.ProductRepository;
import com.example.uwowgo.repository.ShopFollowRepository;
import com.example.uwowgo.repository.ShopRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.ShopService;
import com.example.uwowgo.vo.ShopVo;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {
    private final ShopRepository shopRepository;
    private final ShopFollowRepository shopFollowRepository;
    private final MerchantUserRepository merchantUserRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public List<ShopVo.ShopSummary> list(Integer status, Long userId) {
        List<Shop> shops = status == null ? shopRepository.findAll() : shopRepository.findByStatusOrderByIdAsc(status);
        return buildSummaries(shops, userId);
    }

    @Override
    public ShopVo.ShopDetail detail(Long id, Long userId) {
        Shop shop = getShop(id);
        long followerCount = shopFollowRepository.countByShopId(id);
        long productCount = productRepository.countByShopIdAndStatus(id, 1);
        boolean followed = userId != null && shopFollowRepository.findByShopIdAndUserId(id, userId).isPresent();

        List<MerchantUser> merchantUsers = merchantUserRepository.findByShopIdAndStatus(id, 1);
        Map<Long, User> userMap = userRepository.findAllById(
            merchantUsers.stream().map(MerchantUser::getUserId).toList()
        ).stream().collect(Collectors.toMap(User::getId, Function.identity()));

        return new ShopVo.ShopDetail(
            shop.getId(),
            shop.getShopName(),
            shop.getShopLogo(),
            shop.getSlogan(),
            shop.getDescription(),
            shop.getStatus(),
            productCount,
            followerCount,
            followed,
            shop.getCreatedAt(),
            merchantUsers.stream().map(item -> {
                User user = userMap.get(item.getUserId());
                return new ShopVo.MerchantItem(
                    item.getUserId(),
                    user == null ? null : user.getUsername(),
                    user == null ? null : user.getNickname(),
                    item.getRoleInShop()
                );
            }).toList()
        );
    }

    @Override
    public List<ShopVo.ShopSummary> listFollowed(Long userId) {
        ensureUser(userId);
        List<ShopFollow> follows = shopFollowRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Shop> shops = shopRepository.findAllById(follows.stream().map(ShopFollow::getShopId).toList());
        return buildSummaries(shops, userId);
    }

    @Override
    @Transactional
    public void follow(Long shopId, Long userId) {
        ensureUser(userId);
        getShop(shopId);
        if (shopFollowRepository.findByShopIdAndUserId(shopId, userId).isPresent()) {
            return;
        }
        shopFollowRepository.save(ShopFollow.builder()
            .shopId(shopId)
            .userId(userId)
            .build());
    }

    @Override
    @Transactional
    public void unfollow(Long shopId, Long userId) {
        ensureUser(userId);
        shopFollowRepository.findByShopIdAndUserId(shopId, userId).ifPresent(shopFollowRepository::delete);
    }

    private List<ShopVo.ShopSummary> buildSummaries(List<Shop> shops, Long userId) {
        Collection<Long> shopIds = shops.stream().map(Shop::getId).toList();
        Map<Long, Long> productCountMap = productRepository.findByShopIdIn(shopIds).stream()
            .filter(product -> product.getStatus() != null && product.getStatus() == 1)
            .collect(Collectors.groupingBy(Product::getShopId, Collectors.counting()));
        Map<Long, Long> followerCountMap = shopFollowRepository.findByShopIdIn(shopIds).stream()
            .collect(Collectors.groupingBy(ShopFollow::getShopId, Collectors.counting()));
        Map<Long, Boolean> followedMap = userId == null
            ? Map.of()
            : shopFollowRepository.findByUserIdAndShopIdIn(userId, shopIds).stream()
                .collect(Collectors.toMap(ShopFollow::getShopId, item -> true, (left, right) -> left));

        return shops.stream()
            .sorted((left, right) -> Long.compare(left.getId(), right.getId()))
            .map(shop -> new ShopVo.ShopSummary(
                shop.getId(),
                shop.getShopName(),
                shop.getShopLogo(),
                shop.getSlogan(),
                shop.getDescription(),
                shop.getStatus(),
                productCountMap.getOrDefault(shop.getId(), 0L),
                followerCountMap.getOrDefault(shop.getId(), 0L),
                followedMap.getOrDefault(shop.getId(), false)
            ))
            .toList();
    }

    private Shop getShop(Long id) {
        return shopRepository.findById(id).orElseThrow(() -> new BusinessException("店铺不存在"));
    }

    private User ensureUser(Long userId) {
        return userRepository.findById(userId).filter(user -> !Objects.equals(user.getStatus(), 0))
            .orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
