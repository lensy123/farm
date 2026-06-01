package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "提交订单请求")
public class PlaceOrderDTO {

    @NotBlank(message = "订单类型不能为空")
    @Schema(description = "用餐方式", allowableValues = {"reservation", "dine_in"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderType;

    @NotNull(message = "用餐人数不能为空")
    @Min(value = 1, message = "用餐人数至少为 1")
    @Schema(description = "用餐人数", example = "4")
    private Integer peopleCount;

    @NotEmpty(message = "菜品不能为空")
    @Valid
    @Schema(description = "菜品列表（直接传菜品，不从购物车读取）")
    private List<CartItemRequest> cartItems;

    @Valid
    @Schema(description = "预订信息（orderType=reservation 时必填）")
    private ReservationInfoDTO reservation;

    @Size(max = 512, message = "备注最长 512 个字符")
    @Schema(description = "订单备注")
    private String remark;

    @Data
    @Schema(description = "下单菜品项")
    public static class CartItemRequest {

        @NotNull(message = "菜品ID不能为空")
        @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long dishId;

        @Min(value = 1, message = "数量至少为 1")
        @Schema(description = "数量", defaultValue = "1")
        private Integer quantity;
    }
}
