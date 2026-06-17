package com.example.uwowgo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class UserDto {
    private UserDto() {
    }

    public record SaveRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(max = 50, message = "用户名长度不能超过50")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(max = 100, message = "密码长度不能超过100")
        String password,

        @Size(max = 50, message = "昵称长度不能超过50")
        String nickname,

        @Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
        String phone,

        @Email(message = "邮箱格式不正确")
        String email,

        @NotBlank(message = "角色不能为空")
        String role,

        @NotNull(message = "状态不能为空")
        Integer status
    ) {
    }

    public record StatusRequest(@NotNull(message = "状态不能为空") Integer status) {
    }
}
