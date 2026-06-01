package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "菜品详情（用户端，含评价摘要）")
public class DishDetailVO {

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

    @Schema(description = "原价（分）")
    private Long originalPrice;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "菜品描述")
    private String description;

    @Schema(description = "是否招牌推荐")
    private Integer isRecommended;

    @Schema(description = "累计销量")
    private Integer sales;

    @Schema(description = "平均评分")
    private BigDecimal avgRating;

    @Schema(description = "评价数量")
    private Integer reviewCount;
}
