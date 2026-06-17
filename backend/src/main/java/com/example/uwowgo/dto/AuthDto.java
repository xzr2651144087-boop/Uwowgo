package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDto {
    private AuthDto() {
    }

    public record LoginRequest(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password
    ) {
    }
}
