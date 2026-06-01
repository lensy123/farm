package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "分类状态修改请求")
public class StatusUpdateRequest {

    @NotNull(message = "状态值不能为空")
    @Schema(description = "状态：1=启用，0=禁用", example = "1")
    private Integer status;
}
