package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public final class AddressDto {
    private AddressDto() {
    }

    public record SaveRequest(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotBlank(message = "收货人不能为空") String receiverName,
        @NotBlank(message = "联系电话不能为空")
        @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
        String receiverPhone,
        @NotBlank(message = "省份不能为空") String province,
        @NotBlank(message = "城市不能为空") String city,
        @NotBlank(message = "区县不能为空") String district,
        @NotBlank(message = "详细地址不能为空") String detailAddress,
        @NotNull(message = "默认标记不能为空") Integer isDefault
    ) {
    }
}
