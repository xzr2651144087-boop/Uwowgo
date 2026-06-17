package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.AddressDto;
import com.example.uwowgo.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/addresses")
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    public ApiResponse<?> listByUser(@RequestParam Long userId) {
        return ApiResponse.success(addressService.getByUserId(userId));
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody AddressDto.SaveRequest request) {
        return ApiResponse.success(addressService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody AddressDto.SaveRequest request) {
        return ApiResponse.success(addressService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id, @RequestParam Long userId) {
        addressService.delete(id, userId);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/default")
    public ApiResponse<?> setDefault(@PathVariable Long id, @RequestParam Long userId) {
        return ApiResponse.success(addressService.setDefault(id, userId));
    }
}
