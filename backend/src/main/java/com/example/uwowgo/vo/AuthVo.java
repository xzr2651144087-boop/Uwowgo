package com.example.uwowgo.vo;

public final class AuthVo {
    private AuthVo() {
    }

    public record LoginResponse(
        Long userId,
        String username,
        String nickname,
        String phone,
        String role,
        Integer status,
        String token
    ) {
    }
}
