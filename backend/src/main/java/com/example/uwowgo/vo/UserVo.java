package com.example.uwowgo.vo;

import java.time.LocalDateTime;

public final class UserVo {
    private UserVo() {
    }

    public record UserInfo(
        Long id,
        String username,
        String nickname,
        String phone,
        String email,
        String role,
        Integer status,
        LocalDateTime createdAt
    ) {
    }
}
