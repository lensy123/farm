package com.farmstay.service;

import com.farmstay.dto.CreatePayDTO;
import com.farmstay.vo.PrepayVO;

public interface PaymentService {

    /**
     * 创建预支付订单，返回小程序调起支付所需参数
     */
    PrepayVO createPrepay(Long userId, CreatePayDTO dto);

    /**
     * 处理微信支付回调通知
     *
     * @param requestId  WeChatpay-Serial 请求头（证书序列号）
     * @param timestamp  WeChatpay-Timestamp 请求头（时间戳）
     * @param nonce      WeChatpay-Nonce 请求头（随机串）
     * @param signature  WeChatpay-Signature 请求头（签名）
     * @param body       回调请求体（JSON 字符串）
     */
    void handleNotify(String requestId, String timestamp, String nonce,
                      String signature, String body);

}
