package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Schema(description = "菜品评分统计")
public class DishRatingVO {

    @Schema(description = "菜品ID")
    private Long dishId;

    @Schema(description = "菜品名称")
    private String dishName;

    @Schema(description = "平均评分，保留一位小数")
    private BigDecimal avgRating;

    @Schema(description = "评价总数")
    private Integer reviewCount;

    @Schema(description = "评分分布：{5: 数量, 4: 数量, 3: 数量, 2: 数量, 1: 数量}")
    private Map<Integer, Integer> ratingDistribution;
}
