package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "订单列表项（简化版）")
public class OrderListVO {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "订单状态")
    private String status;

    @Schema(description = "状态中文描述")
    private String statusText;

    @Schema(description = "订单总金额（分）")
    private Long totalAmount;

    @Schema(description = "定金金额（分）")
    private Long depositAmount;

    @Schema(description = "用餐人数")
    private Integer peopleCount;

    @Schema(description = "菜品数量")
    private Integer itemCount;

    @Schema(description = "首件菜品名称（预览用）")
    private String firstItemName;

    @Schema(description = "用户昵称（管理端返回）")
    private String userNickname;

    @Schema(description = "创建时间")
    private String createdAt;
}
