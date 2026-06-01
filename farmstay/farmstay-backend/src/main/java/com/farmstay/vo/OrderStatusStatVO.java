package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单状态分布")
public class OrderStatusStatVO {

    @Schema(description = "订单状态码")
    private String status;

    @Schema(description = "该状态订单数量")
    private Integer count;
}
