package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "桌位保存请求（新增/修改共用，修改时 table_no 不可改）")
public class TableDTO {

    @NotBlank(message = "桌号不能为空")
    @Schema(description = "桌号，如 A01、大厅01", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tableNo;

    @NotNull(message = "容纳人数不能为空")
    @Min(value = 1, message = "容纳人数必须 >= 1")
    @Schema(description = "建议容纳人数", requiredMode = Schema.RequiredMode.REQUIRED, example = "4")
    private Integer capacity;

    @Schema(description = "区域：大厅/包间/院子", example = "大厅")
    private String area;

    @Schema(description = "排序值")
    private Integer sort;
}
