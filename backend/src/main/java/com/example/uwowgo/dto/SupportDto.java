package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class SupportDto {
    private SupportDto() {
    }

    public record CreateTicketRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        Long orderId,
        @NotBlank(message = "工单主题不能为空") String subject,
        @NotBlank(message = "咨询内容不能为空") String content
    ) {
    }

    public record SendMessageRequest(
        @NotNull(message = "发送人ID不能为空") Long senderId,
        @NotBlank(message = "发送人角色不能为空") String senderRole,
        @NotBlank(message = "消息内容不能为空") String content
    ) {
    }

    public record UpdateStatusRequest(@NotBlank(message = "工单状态不能为空") String status) {
    }
}
