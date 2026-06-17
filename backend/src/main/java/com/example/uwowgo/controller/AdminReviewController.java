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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {
    private final ReviewService reviewService;

    @GetMapping
    public ApiResponse<?> list(
        @RequestParam(required = false) Long shopId,
        @RequestParam(required = false) Long productId,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(reviewService.getAdminReviews(shopId, productId, page, size));
    }

    @PostMapping("/{id}/reply")
    public ApiResponse<?> reply(
        @PathVariable Long id,
        @Valid @RequestBody ReviewDto.ReplyRequest request,
        @RequestHeader(value = "X-User-Id", required = false) Long operatorId,
        @RequestHeader(value = "X-User-Role", required = false) String operatorRole
    ) {
        return ApiResponse.success(reviewService.reply(id, request, operatorId, operatorRole));
    }
}
