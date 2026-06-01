package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量排序请求")
public class BatchSortDTO {

    @Valid
    @NotNull(message = "排序列表不能为空")
    @Schema(description = "排序项列表")
    private List<SortItem> items;

    @Data
    @Schema(description = "排序项")
    public static class SortItem {

        @NotNull(message = "ID不能为空")
        @Schema(description = "记录ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long id;

        @NotNull(message = "排序值不能为空")
        @Schema(description = "新排序值", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer sort;
    }
}
