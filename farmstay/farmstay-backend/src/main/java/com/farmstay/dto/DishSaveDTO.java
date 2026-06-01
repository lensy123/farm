package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "菜品保存请求（新增/修改共用）")
public class DishSaveDTO {

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "所属分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long categoryId;

    @NotBlank(message = "菜品名称不能为空")
    @Size(max = 128, message = "菜品名称最长 128 个字符")
    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "菜品图片URL")
    private String image;

    @NotNull(message = "售价不能为空")
    @Min(value = 0, message = "售价必须 >= 0")
    @Schema(description = "售价（单位：分）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long price;

    @Schema(description = "原价（单位：分），展示划线价时使用")
    private Long originalPrice;

    @Schema(description = "单位", example = "份")
    private String unit;

    @Schema(description = "库存数量，-1 表示不限库存")
    private Integer stock;

    @Schema(description = "菜品描述")
    private String description;

    @Schema(description = "是否招牌推荐：0=否，1=是")
    private Integer isRecommended;

    @Schema(description = "排序值")
    private Integer sort;
}
