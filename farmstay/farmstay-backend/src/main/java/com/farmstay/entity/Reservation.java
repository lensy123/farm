package com.farmstay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_reservation")
public class Reservation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联订单ID，一对一 */
    private Long orderId;

    /** 预订日期 */
    private LocalDate reservationDate;

    /** 预订时段，如 12:00 */
    private String reservationTime;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 指定桌位ID */
    private Long tableId;

    /** 预订备注 */
    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
