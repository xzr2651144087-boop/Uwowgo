package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.entity.UserNotification;
import com.example.uwowgo.repository.UserNotificationRepository;
import com.example.uwowgo.service.NotificationService;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final UserNotificationRepository userNotificationRepository;

    @Override
    @Transactional
    public void create(Long userId, String title, String content, String bizType, Long bizId) {
        if (userId == null) {
            return;
        }
        userNotificationRepository.save(UserNotification.builder()
            .userId(userId)
            .title(title)
            .content(content)
            .bizType(bizType)
            .bizId(bizId)
            .readStatus(0)
            .build());
    }

    @Override
    public PageResult<Map<String, Object>> listByUser(Long userId, int page, int size) {
        var result = userNotificationRepository.findByUserIdOrderByCreatedAtDesc(
            userId,
            PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        var records = result.getContent().stream().map(this::toRow).toList();
        return new PageResult<>(records, result.getTotalElements(), Math.max(page, 1), size);
    }

    @Override
    public long unreadCount(Long userId) {
        return userNotificationRepository.countByUserIdAndReadStatus(userId, 0);
    }

    @Override
    @Transactional
    public void markRead(Long userId, Long notificationId) {
        UserNotification notification = userNotificationRepository.findById(notificationId)
            .orElseThrow(() -> new BusinessException("消息不存在"));
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该消息");
        }
        if (notification.getReadStatus() == 0) {
            notification.setReadStatus(1);
            notification.setReadAt(LocalDateTime.now());
            userNotificationRepository.save(notification);
        }
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        var list = userNotificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        LocalDateTime now = LocalDateTime.now();
        list.forEach(item -> {
            if (item.getReadStatus() == 0) {
                item.setReadStatus(1);
                item.setReadAt(now);
            }
        });
        userNotificationRepository.saveAll(list);
    }

    private Map<String, Object> toRow(UserNotification notification) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", notification.getId());
        row.put("userId", notification.getUserId());
        row.put("title", notification.getTitle());
        row.put("content", notification.getContent());
        row.put("bizType", notification.getBizType());
        row.put("bizId", notification.getBizId());
        row.put("readStatus", notification.getReadStatus());
        row.put("readAt", notification.getReadAt());
        row.put("createdAt", notification.getCreatedAt());
        return row;
    }
}
