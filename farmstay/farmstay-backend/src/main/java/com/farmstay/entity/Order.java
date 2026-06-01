package com.farmstay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_order")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号：yyyyMMdd + 6位序号 */
    private String orderNo;

    private Long userId;

    /** 订单类型：reservation / dine_in */
    private String orderType;

    /** 订单状态 */
    private String status;

    /** 总金额（分） */
    private Long totalAmount;

    /** 定金金额（分） */
    private Long depositAmount;

    /** 用餐人数 */
    private Integer peopleCount;

    /** 桌位ID */
    private Long tableId;

    /** 订单备注 */
    private String remark;

    /** 取消原因 */
    private String cancelReason;

    /** 完成时间 */
    private LocalDateTime completedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
