package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.CartDto;
import com.example.uwowgo.service.CartService;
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
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ApiResponse<?> getCart(@RequestParam Long userId) {
        return ApiResponse.success(cartService.getCart(userId));
    }

    @PostMapping("/add")
    public ApiResponse<?> add(@Valid @RequestBody CartDto.AddRequest request) {
        return ApiResponse.success(cartService.addToCart(request));
    }

    @PutMapping("/update/{id}")
    public ApiResponse<?> updateQuantity(@PathVariable Long id, @Valid @RequestBody CartDto.UpdateQuantityRequest request) {
        return ApiResponse.success(cartService.updateQuantity(id, request));
    }

    @PutMapping("/select/{id}")
    public ApiResponse<?> updateSelected(@PathVariable Long id, @Valid @RequestBody CartDto.UpdateSelectedRequest request) {
        return ApiResponse.success(cartService.updateSelected(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ApiResponse<?> delete(@PathVariable Long id, @RequestParam Long userId) {
        cartService.deleteItem(id, userId);
        return ApiResponse.success();
    }

    @PostMapping("/clear")
    public ApiResponse<?> clear(@Valid @RequestBody CartDto.ClearRequest request) {
        cartService.clearCart(request.userId());
        return ApiResponse.success();
    }
}
