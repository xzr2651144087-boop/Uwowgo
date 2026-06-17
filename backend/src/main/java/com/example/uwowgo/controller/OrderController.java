package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.OrderDto;
import com.example.uwowgo.dto.ShipmentDto;
import com.example.uwowgo.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    public ApiResponse<?> list(
        @RequestParam Long userId,
        @RequestParam(required = false) String orderStatus,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(orderService.getUserOrders(userId, orderStatus, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<?> detail(@PathVariable Long id) {
        return ApiResponse.success(orderService.getOrderDetail(id));
    }

    @PostMapping("/create-from-cart")
    public ApiResponse<?> createFromCart(@Valid @RequestBody OrderDto.CreateFromCartRequest request) {
        return ApiResponse.success(orderService.createOrderFromCart(request));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<?> cancel(
        @PathVariable Long id,
        @Valid @RequestBody OrderDto.CancelRequest request,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        String operatorType = StringUtils.hasText(role) ? role : "USER";
        return ApiResponse.success(orderService.cancelOrder(id, request.userId(), operatorType));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<?> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody OrderDto.UpdateStatusRequest request,
        @RequestHeader(value = "X-User-Id", required = false) Long operatorId,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        return ApiResponse.success(orderService.updateOrderStatus(id, request.orderStatus(), operatorId, role));
    }

    @PostMapping("/{id}/ship")
    public ApiResponse<?> ship(
        @PathVariable Long id,
        @Valid @RequestBody ShipmentDto.ShipRequest request,
        @RequestHeader(value = "X-User-Id", required = false) Long operatorId,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        return ApiResponse.success(orderService.shipOrder(id, request, operatorId, role));
    }
}
