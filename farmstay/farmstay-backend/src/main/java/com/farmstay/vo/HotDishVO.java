package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "热门菜品排行")
public class HotDishVO {

    @Schema(description = "菜品ID")
    private Long dishId;

    @Schema(description = "菜品名称")
    private String dishName;

    @Schema(description = "菜品图片URL")
    private String dishImage;

    @Schema(description = "销售总数量")
    private Integer totalQuantity;

    @Schema(description = "销售总金额（分）")
    private Long totalAmount;
}
