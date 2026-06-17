package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<?> list(
        @RequestParam Long userId,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(notificationService.listByUser(userId, page, size));
    }

    @GetMapping("/unread-count")
    public ApiResponse<?> unreadCount(@RequestParam Long userId) {
        return ApiResponse.success(notificationService.unreadCount(userId));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<?> markRead(@PathVariable Long id, @RequestParam Long userId) {
        notificationService.markRead(userId, id);
        return ApiResponse.success();
    }

    @PostMapping("/read-all")
    public ApiResponse<?> markAllRead(@RequestParam Long userId) {
        notificationService.markAllRead(userId);
        return ApiResponse.success();
    }
}
