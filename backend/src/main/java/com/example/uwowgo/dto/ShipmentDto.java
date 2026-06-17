package com.example.uwowgo.dto;

import jakarta.validation.constraints.NotBlank;

public final class ShipmentDto {
    private ShipmentDto() {
    }

    public record ShipRequest(
        @NotBlank(message = "物流公司不能为空") String logisticsCompany,
        @NotBlank(message = "运单号不能为空") String trackingNo
    ) {
    }
}
