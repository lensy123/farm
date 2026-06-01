package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量操作请求（上下架/删除等）")
public class BatchStatusDTO {

    @NotEmpty(message = "ID列表不能为空")
    @Schema(description = "菜品ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> ids;

    @NotNull(message = "状态值不能为空")
    @Schema(description = "目标状态：1=上架，0=下架", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}
