package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "订单详情")
public class OrderVO {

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

    @Schema(description = "桌号")
    private String tableNo;

    @Schema(description = "订单备注")
    private String remark;

    @Schema(description = "取消原因")
    private String cancelReason;

    @Schema(description = "订单明细")
    private List<OrderItemVO> items;

    @Schema(description = "预订信息")
    private ReservationVO reservation;

    @Schema(description = "支付记录")
    private List<PaymentVO> payments;

    @Schema(description = "用户昵称（管理端返回）")
    private String userNickname;

    @Schema(description = "用户头像（管理端返回）")
    private String userAvatar;

    @Schema(description = "用户手机号（管理端返回）")
    private String userPhone;

    @Schema(description = "创建时间")
    private String createdAt;

    @Schema(description = "更新时间")
    private String updatedAt;
}
