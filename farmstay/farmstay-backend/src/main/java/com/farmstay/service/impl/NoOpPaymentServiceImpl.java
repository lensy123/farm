package com.farmstay.service.impl;

import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.CreatePayDTO;
import com.farmstay.service.PaymentService;
import com.farmstay.vo.PrepayVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "wechat.pay.enabled", havingValue = "false")
public class NoOpPaymentServiceImpl implements PaymentService {

    @Override
    public PrepayVO createPrepay(Long userId, CreatePayDTO dto) {
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "支付功能未启用");
    }

    @Override
    public void handleNotify(String serialNo, String timestamp, String nonce,
                             String signature, String body) {
        log.warn("收到支付回调但支付功能未启用");
    }
}
