package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "营业额趋势")
public class StatTrendVO {

    @Schema(description = "日期列表", example = "[\"2026-05-24\",\"2026-05-25\",...]")
    private List<String> dates;

    @Schema(description = "对应日期的营业额列表（分）", example = "[39800,52000,...]")
    private List<Long> amounts;
}
