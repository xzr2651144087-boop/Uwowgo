package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.NoGenerator;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.AfterSaleDto;
import com.example.uwowgo.entity.AfterSale;
import com.example.uwowgo.entity.OrderEntity;
import com.example.uwowgo.entity.OrderItem;
import com.example.uwowgo.repository.AfterSaleRepository;
import com.example.uwowgo.repository.OrderItemRepository;
import com.example.uwowgo.repository.OrderRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.AfterSaleService;
import com.example.uwowgo.service.NotificationService;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AfterSaleServiceImpl implements AfterSaleService {
    private static final List<String> ACTIVE_STATUSES = List.of("APPLYING", "APPROVED");

    private final AfterSaleRepository afterSaleRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public AfterSale create(AfterSaleDto.SaveRequest request) {
        userRepository.findById(request.userId()).orElseThrow(() -> new BusinessException("用户不存在"));
        OrderEntity order = orderRepository.findByIdAndUserId(request.orderId(), request.userId())
            .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!List.of("RECEIVED", "COMPLETED").contains(order.getOrderStatus())) {
            throw new BusinessException("签收后才能申请售后");
        }

        String serviceType = request.serviceType().trim().toUpperCase();
        if (!List.of("REFUND", "RETURN_REFUND", "EXCHANGE").contains(serviceType)) {
            throw new BusinessException("不支持的售后类型");
        }

        if (request.orderItemId() != null) {
            OrderItem item = orderItemRepository.findById(request.orderItemId())
                .orElseThrow(() -> new BusinessException("订单明细不存在"));
            if (!order.getId().equals(item.getOrderId())) {
                throw new BusinessException("订单明细与订单不匹配");
            }
            if (afterSaleRepository.existsByOrderItemIdAndStatusIn(request.orderItemId(), ACTIVE_STATUSES)) {
                throw new BusinessException("该商品已有处理中售后申请");
            }
        } else if (afterSaleRepository.existsByOrderIdAndStatusIn(request.orderId(), ACTIVE_STATUSES)) {
            throw new BusinessException("该订单已有处理中售后申请");
        }

        AfterSale afterSale = afterSaleRepository.save(AfterSale.builder()
            .afterSaleNo(NoGenerator.generate("AS"))
            .orderId(request.orderId())
            .orderItemId(request.orderItemId())
            .userId(request.userId())
            .serviceType(serviceType)
            .reason(request.reason())
            .refundAmount(request.refundAmount())
            .status("APPLYING")
            .build());
        notificationService.create(
            order.getUserId(),
            "售后申请已提交",
            "售后单 " + afterSale.getAfterSaleNo() + " 已提交，等待平台处理。",
            "AFTER_SALE",
            afterSale.getId()
        );
        return afterSale;
    }

    @Override
    public List<Map<String, Object>> getUserAfterSales(Long userId) {
        return afterSaleRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(item -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", item.getId());
                row.put("afterSaleNo", item.getAfterSaleNo());
                row.put("orderId", item.getOrderId());
                row.put("orderItemId", item.getOrderItemId());
                row.put("serviceType", item.getServiceType());
                row.put("reason", item.getReason());
                row.put("refundAmount", item.getRefundAmount());
                row.put("status", item.getStatus());
                row.put("createdAt", item.getCreatedAt());
                row.put("handledAt", item.getHandledAt());
                return row;
            }).toList();
    }

    @Override
    public PageResult<Map<String, Object>> getAdminAfterSales(String status, int page, int size) {
        Specification<AfterSale> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<AfterSale> result = afterSaleRepository.findAll(
            specification,
            PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        List<Map<String, Object>> records = result.getContent().stream().map(item -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getId());
            row.put("afterSaleNo", item.getAfterSaleNo());
            row.put("orderId", item.getOrderId());
            row.put("userId", item.getUserId());
            row.put("serviceType", item.getServiceType());
            row.put("reason", item.getReason());
            row.put("refundAmount", item.getRefundAmount());
            row.put("status", item.getStatus());
            row.put("createdAt", item.getCreatedAt());
            row.put("handledAt", item.getHandledAt());
            return row;
        }).toList();
        return new PageResult<>(records, result.getTotalElements(), Math.max(page, 1), size);
    }

    @Override
    @Transactional
    public AfterSale handle(Long id, String status) {
        AfterSale afterSale = afterSaleRepository.findById(id).orElseThrow(() -> new BusinessException("售后申请不存在"));
        String targetStatus = status == null ? "" : status.trim().toUpperCase();
        if (!List.of("APPROVED", "REJECTED", "COMPLETED").contains(targetStatus)) {
            throw new BusinessException("不支持的售后处理状态");
        }
        afterSale.setStatus(targetStatus);
        afterSale.setHandledAt(LocalDateTime.now());
        AfterSale saved = afterSaleRepository.save(afterSale);
        notificationService.create(
            afterSale.getUserId(),
            "售后状态已更新",
            "售后单 " + afterSale.getAfterSaleNo() + " 当前状态：" + targetStatus,
            "AFTER_SALE",
            afterSale.getId()
        );
        return saved;
    }
}
