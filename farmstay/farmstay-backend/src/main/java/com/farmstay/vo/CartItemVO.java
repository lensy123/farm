package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "购物车单品项")
public class CartItemVO {

    @Schema(description = "购物车记录ID")
    private Long id;

    @Schema(description = "菜品ID")
    private Long dishId;

    @Schema(description = "菜品名称（快照）")
    private String dishName;

    @Schema(description = "菜品图片（快照）")
    private String dishImage;

    @Schema(description = "菜品单价（分）")
    private Long dishPrice;

    @Schema(description = "所属分类名称")
    private String categoryName;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "小计金额（分）")
    private Long subtotal;
}
