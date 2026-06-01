package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "购物车")
public class CartVO {

    @Schema(description = "购物车明细列表")
    private List<CartItemVO> items;

    @Schema(description = "总金额（分）")
    private Long totalAmount;

    @Schema(description = "商品总数量")
    private Integer totalCount;
}
