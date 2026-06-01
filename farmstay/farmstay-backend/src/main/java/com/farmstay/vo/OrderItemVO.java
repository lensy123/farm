package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单明细")
public class OrderItemVO {

    @Schema(description = "明细ID")
    private Long id;

    @Schema(description = "菜品ID")
    private Long dishId;

    @Schema(description = "菜品名称（下单时快照）")
    private String dishName;

    @Schema(description = "菜品图片（下单时快照）")
    private String dishImage;

    @Schema(description = "菜品单价（分，下单时快照）")
    private Long dishPrice;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "小计金额（分）")
    private Long subtotal;
}
