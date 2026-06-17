package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.ReviewDto;
import com.example.uwowgo.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping
    public ApiResponse<?> list(@RequestParam Long productId) {
        return ApiResponse.success(reviewService.getProductReviews(productId));
    }

    @GetMapping("/user")
    public ApiResponse<?> listByUser(@RequestParam Long userId) {
        return ApiResponse.success(reviewService.getUserReviews(userId));
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody ReviewDto.SaveRequest request) {
        return ApiResponse.success(reviewService.create(request));
    }

    @PostMapping("/{id}/append")
    public ApiResponse<?> append(@PathVariable Long id, @Valid @RequestBody ReviewDto.AppendRequest request) {
        return ApiResponse.success(reviewService.append(id, request));
    }
}
