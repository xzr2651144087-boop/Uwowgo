package com.example.uwowgo.controller;

import com.example.uwowgo.common.ApiResponse;
import com.example.uwowgo.dto.SupportDto;
import com.example.uwowgo.service.SupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/support")
public class SupportController {
    private final SupportService supportService;

    @GetMapping("/tickets")
    public ApiResponse<?> listByUser(@RequestParam Long userId) {
        return ApiResponse.success(supportService.getUserTickets(userId));
    }

    @GetMapping("/tickets/admin")
    public ApiResponse<?> adminList(
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(supportService.getAdminTickets(status, page, size));
    }

    @GetMapping("/tickets/{id}")
    public ApiResponse<?> detail(
        @PathVariable Long id,
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        return ApiResponse.success(supportService.getTicketDetail(id, userId, role));
    }

    @PostMapping("/tickets")
    public ApiResponse<?> create(@Valid @RequestBody SupportDto.CreateTicketRequest request) {
        return ApiResponse.success(supportService.createTicket(request));
    }

    @PostMapping("/tickets/{id}/messages")
    public ApiResponse<?> sendMessage(@PathVariable Long id, @Valid @RequestBody SupportDto.SendMessageRequest request) {
        return ApiResponse.success(supportService.sendMessage(id, request));
    }

    @PutMapping("/tickets/{id}/status")
    public ApiResponse<?> updateStatus(@PathVariable Long id, @Valid @RequestBody SupportDto.UpdateStatusRequest request) {
        return ApiResponse.success(supportService.updateStatus(id, request.status()));
    }
}
