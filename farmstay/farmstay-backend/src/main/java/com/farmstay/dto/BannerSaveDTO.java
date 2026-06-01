package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Banner保存请求（新增/修改共用）")
public class BannerSaveDTO {

    @Schema(description = "Banner 标题")
    private String title;

    @NotBlank(message = "图片URL不能为空")
    @Size(max = 512, message = "图片URL最长 512 个字符")
    @Schema(description = "Banner 图片URL", requiredMode = Schema.RequiredMode.REQUIRED)
    private String imageUrl;

    @NotBlank(message = "跳转类型不能为空")
    @Schema(description = "跳转类型：dish/category/page/none",
            requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"dish", "category", "page", "none"})
    private String linkType;

    @Schema(description = "跳转值（菜品ID / 分类ID / 页面路径）")
    private String linkValue;

    @NotNull(message = "排序值不能为空")
    @Schema(description = "排序值", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;
}
