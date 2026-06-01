package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "分类新增/修改请求")
public class CategorySaveRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 64, message = "分类名称最长 64 个字符")
    @Schema(description = "分类名称", example = "招牌菜")
    private String name;

    @Schema(description = "分类图标 URL")
    private String icon;

    @Schema(description = "排序值（越小越靠前）", example = "1")
    private Integer sort;
}
