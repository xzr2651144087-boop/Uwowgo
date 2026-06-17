package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import java.util.Map;

public interface NotificationService {
    void create(Long userId, String title, String content, String bizType, Long bizId);

    PageResult<Map<String, Object>> listByUser(Long userId, int page, int size);

    long unreadCount(Long userId);

    void markRead(Long userId, Long notificationId);

    void markAllRead(Long userId);
}
