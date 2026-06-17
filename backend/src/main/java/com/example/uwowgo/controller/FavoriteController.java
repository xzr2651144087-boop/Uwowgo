package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.FavoriteDto;
import com.example.uwowgo.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;

    @GetMapping
    public ApiResponse<?> list(@RequestParam Long userId) {
        return ApiResponse.success(favoriteService.listByUser(userId));
    }

    @PostMapping
    public ApiResponse<?> add(@Valid @RequestBody FavoriteDto.SaveRequest request) {
        favoriteService.add(request);
        return ApiResponse.success();
    }

    @DeleteMapping
    public ApiResponse<?> remove(@RequestParam Long userId, @RequestParam Long productId) {
        favoriteService.remove(userId, productId);
        return ApiResponse.success();
    }
}
