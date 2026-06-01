package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "订单状态操作请求")
public class OrderStatusActionDTO {

    @NotBlank(message = "操作类型不能为空")
    @Schema(description = "操作类型：accept(接单)/ready(待上菜)/complete(完成)/settle(结账)/arrive(到店)/cancel(取消)",
            requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"accept", "ready", "complete", "settle", "arrive", "cancel"})
    private String action;

    @Schema(description = "取消原因（action=cancel 时需要）")
    private String reason;
}
