package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.service.BrowsingHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/browsing-history")
public class BrowsingHistoryController {
    private final BrowsingHistoryService browsingHistoryService;

    @GetMapping
    public ApiResponse<?> list(@RequestParam Long userId, @RequestParam(required = false) Integer size) {
        return ApiResponse.success(browsingHistoryService.listByUser(userId, size));
    }

    @PostMapping
    public ApiResponse<?> record(@RequestParam Long userId, @RequestParam Long productId) {
        browsingHistoryService.record(userId, productId);
        return ApiResponse.success();
    }

    @DeleteMapping
    public ApiResponse<?> remove(@RequestParam Long userId, @RequestParam(required = false) Long productId) {
        if (productId == null) {
            browsingHistoryService.clear(userId);
        } else {
            browsingHistoryService.remove(userId, productId);
        }
        return ApiResponse.success();
    }
}
