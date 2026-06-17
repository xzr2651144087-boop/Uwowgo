package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shops")
public class ShopController {
    private final ShopService shopService;

    @GetMapping
    public ApiResponse<?> list(
        @RequestParam(required = false) Integer status,
        @RequestHeader(value = "X-User-Id", required = false) Long userId
    ) {
        return ApiResponse.success(shopService.list(status, userId));
    }

    @GetMapping("/follows")
    public ApiResponse<?> listFollowed(@RequestParam Long userId) {
        return ApiResponse.success(shopService.listFollowed(userId));
    }

    @GetMapping("/{id}")
    public ApiResponse<?> detail(
        @PathVariable Long id,
        @RequestHeader(value = "X-User-Id", required = false) Long userId
    ) {
        return ApiResponse.success(shopService.detail(id, userId));
    }

    @PostMapping("/{id}/follow")
    public ApiResponse<?> follow(@PathVariable Long id, @RequestParam Long userId) {
        shopService.follow(id, userId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/follow")
    public ApiResponse<?> unfollow(@PathVariable Long id, @RequestParam Long userId) {
        shopService.unfollow(id, userId);
        return ApiResponse.success();
    }
}
