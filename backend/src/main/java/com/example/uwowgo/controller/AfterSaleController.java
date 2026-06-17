package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.AfterSaleDto;
import com.example.uwowgo.service.AfterSaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/after-sales")
public class AfterSaleController {
    private final AfterSaleService afterSaleService;

    @GetMapping
    public ApiResponse<?> listByUser(@RequestParam Long userId) {
        return ApiResponse.success(afterSaleService.getUserAfterSales(userId));
    }

    @GetMapping("/admin")
    public ApiResponse<?> adminList(
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(afterSaleService.getAdminAfterSales(status, page, size));
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody AfterSaleDto.SaveRequest request) {
        return ApiResponse.success(afterSaleService.create(request));
    }

    @PutMapping("/{id}/handle")
    public ApiResponse<?> handle(@PathVariable Long id, @Valid @RequestBody AfterSaleDto.HandleRequest request) {
        return ApiResponse.success(afterSaleService.handle(id, request.status()));
    }
}
