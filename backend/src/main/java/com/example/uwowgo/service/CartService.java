package com.example.uwowgo.service;

import com.example.uwowgo.dto.CartDto;
import com.example.uwowgo.vo.CartVo;

public interface CartService {
    CartVo.CartSummary getCart(Long userId);

    CartVo.CartSummary addToCart(CartDto.AddRequest request);

    CartVo.CartSummary updateQuantity(Long id, CartDto.UpdateQuantityRequest request);

    CartVo.CartSummary updateSelected(Long id, CartDto.UpdateSelectedRequest request);

    void deleteItem(Long id, Long userId);

    void clearCart(Long userId);
}
