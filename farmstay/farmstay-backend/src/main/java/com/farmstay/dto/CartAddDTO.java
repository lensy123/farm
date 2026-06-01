package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "加入购物车请求")
public class CartAddDTO {

    @NotNull(message = "菜品ID不能为空")
    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long dishId;

    @Min(value = 1, message = "数量至少为 1")
    @Schema(description = "数量", defaultValue = "1")
    private Integer quantity = 1;

    @NotBlank(message = "用餐方式不能为空")
    @Schema(description = "用餐方式：reservation=提前预订，dine_in=到店点餐",
            allowableValues = {"reservation", "dine_in"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderType;
}
