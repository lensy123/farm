package com.farmstay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long dishId;

    /** 菜品名称（下单时快照） */
    private String dishName;

    /** 菜品图片（下单时快照） */
    private String dishImage;

    /** 菜品单价（分，下单时快照） */
    private Long dishPrice;

    private Integer quantity;

    /** 小计金额（分） */
    private Long subtotal;

    private LocalDateTime createdAt;
}
