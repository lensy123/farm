package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "预订信息")
public class ReservationVO {

    @Schema(description = "关联订单ID")
    private Long orderId;

    @Schema(description = "预订日期")
    private String reservationDate;

    @Schema(description = "预订时段")
    private String reservationTime;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "指定桌位ID")
    private Long tableId;

    @Schema(description = "桌号")
    private String tableNo;

    @Schema(description = "预订备注")
    private String remark;

    @Schema(description = "订单号（管理端返回）")
    private String orderNo;

    @Schema(description = "订单状态（管理端返回）")
    private String orderStatus;

    @Schema(description = "订单总金额（分，管理端返回）")
    private Long totalAmount;

    @Schema(description = "定金金额（分，管理端返回）")
    private Long depositAmount;

    @Schema(description = "用餐人数（管理端返回）")
    private Integer peopleCount;

    @Schema(description = "用户昵称（管理端返回）")
    private String userNickname;

    @Schema(description = "用户手机号（管理端返回）")
    private String userPhone;
}
