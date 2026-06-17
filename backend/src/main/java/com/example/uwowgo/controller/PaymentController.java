package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.PaymentDto;
import com.example.uwowgo.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/pay")
    public ApiResponse<?> pay(@Valid @RequestBody PaymentDto.PayRequest request) {
        return ApiResponse.success(paymentService.pay(request));
    }
}
