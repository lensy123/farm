package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "经营概览")
public class StatOverviewVO {

    @Schema(description = "今日营业额（分）")
    private Long todayRevenue;

    @Schema(description = "今日订单数")
    private Integer todayOrderCount;

    @Schema(description = "本周营业额（分）")
    private Long weekRevenue;

    @Schema(description = "本周订单数")
    private Integer weekOrderCount;

    @Schema(description = "本月营业额（分）")
    private Long monthRevenue;

    @Schema(description = "本月订单数")
    private Integer monthOrderCount;
}
