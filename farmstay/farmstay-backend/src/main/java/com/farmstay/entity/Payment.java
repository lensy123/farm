package com.farmstay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_payment")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联订单ID */
    private Long orderId;

    /** 用户ID */
    private Long userId;

    /** 内部支付流水号 */
    private String paymentNo;

    /** 微信支付交易单号（回调回传） */
    private String wxTransactionId;

    /** 微信支付商户订单号（发起支付时传给微信的 out_trade_no） */
    private String outTradeNo;

    /** 支付金额（分） */
    private Long amount;

    /** 支付类型：deposit=定金，full=全款，balance=尾款 */
    private String payType;

    /** 支付状态：pending/success/failed/refunded */
    private String status;

    /** 支付成功时间 */
    private LocalDateTime paidAt;

    /** 退款金额（分） */
    private Long refundAmount;

    /** 退款时间 */
    private LocalDateTime refundAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
