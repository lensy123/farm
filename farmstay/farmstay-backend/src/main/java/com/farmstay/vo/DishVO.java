package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "菜品信息（简要）")
public class DishVO {

    @Schema(description = "菜品ID")
    private Long id;

    @Schema(description = "所属分类ID")
    private Long categoryId;

    @Schema(description = "菜品名称")
    private String name;

    @Schema(description = "菜品图片URL")
    private String image;

    @Schema(description = "售价（分）")
    private Long price;

    @Schema(description = "原价（分），展示划线价时使用")
    private Long originalPrice;

    @Schema(description = "单位", example = "份")
    private String unit;

    @Schema(description = "菜品描述")
    private String description;

    @Schema(description = "是否招牌推荐：0=否，1=是")
    private Integer isRecommended;

    @Schema(description = "排序值")
    private Integer sort;

    @Schema(description = "状态：1=上架，0=下架（管理端返回）")
    private Integer status;

    @Schema(description = "库存数量（管理端返回）")
    private Integer stock;

    @Schema(description = "累计销量（管理端返回）")
    private Integer sales;
}
