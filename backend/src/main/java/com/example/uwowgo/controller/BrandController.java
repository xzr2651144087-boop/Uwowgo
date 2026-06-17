package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.BrandDto;
import com.example.uwowgo.service.BrandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/brands")
public class BrandController {
    private final BrandService brandService;

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(brandService.list());
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody BrandDto.SaveRequest request) {
        return ApiResponse.success(brandService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody BrandDto.SaveRequest request) {
        return ApiResponse.success(brandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        brandService.delete(id);
        return ApiResponse.success();
    }
}
