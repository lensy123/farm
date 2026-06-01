package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "评价提交请求（支持批量评价多个菜品）")
public class ReviewDTO {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orderId;

    @NotEmpty(message = "评价明细不能为空")
    @Valid
    @Schema(description = "评价明细列表")
    private List<ReviewItem> items;

    @Data
    @Schema(description = "单个菜品的评价明细")
    public static class ReviewItem {

        @NotNull(message = "菜品ID不能为空")
        @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long dishId;

        @NotNull(message = "评分不能为空")
        @Min(value = 1, message = "评分最小为1")
        @Max(value = 5, message = "评分最大为5")
        @Schema(description = "评分：1~5 星", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
        private Integer rating;

        @Size(max = 1024, message = "评价内容最长 1024 个字符")
        @Schema(description = "评价内容", maxLength = 1024)
        private String content;

        @Schema(description = "评价图片URL列表，最多9张")
        private List<String> images;
    }
}
