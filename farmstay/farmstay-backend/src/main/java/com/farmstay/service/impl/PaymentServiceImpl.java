package com.farmstay.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.enums.OrderStatus;
import com.farmstay.common.enums.OrderType;
import com.farmstay.common.enums.PayStatus;
import com.farmstay.common.enums.PayType;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.config.properties.WechatPayProperties;
import com.farmstay.dto.CreatePayDTO;
import com.farmstay.entity.Order;
import com.farmstay.entity.Payment;
import com.farmstay.entity.User;
import com.farmstay.mapper.OrderMapper;
import com.farmstay.mapper.PaymentMapper;
import com.farmstay.mapper.UserMapper;
import com.farmstay.service.PaymentService;
import com.farmstay.vo.PrepayVO;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.core.util.PemUtil;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Slf4j
@Service
@ConditionalOnProperty(name = "wechat.pay.enabled", havingValue = "true", matchIfMissing = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final Config wechatPayConfig;
    private final JsapiService jsapiService;
    private final WechatPayProperties wechatPayProperties;

    private static final DateTimeFormatter PAY_NO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public PaymentServiceImpl(PaymentMapper paymentMapper, OrderMapper orderMapper,
                               UserMapper userMapper, Config wechatPayConfig,
                               JsapiService jsapiService, WechatPayProperties wechatPayProperties) {
        this.paymentMapper = paymentMapper;
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
        this.wechatPayConfig = wechatPayConfig;
        this.jsapiService = jsapiService;
        this.wechatPayProperties = wechatPayProperties;
    }

    // ========================
    // 创建预支付
    // ========================

    @Override
    @Transactional
    public PrepayVO createPrepay(Long userId, CreatePayDTO dto) {
        // 1. 查询订单
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, dto.getOrderNo())
        );
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 2. 确定支付类型和金额
        PayType payType = determinePayType(order, dto.getPayType());
        long payAmount = switch (payType) {
            case DEPOSIT -> order.getDepositAmount();
            case FULL, BALANCE -> order.getTotalAmount();
        };

        if (payAmount <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "支付金额必须大于 0");
        }

        // 3. 校验订单状态允许发起支付
        if (payType == PayType.DEPOSIT) {
            if (!OrderStatus.WAIT_DEPOSIT.getCode().equals(order.getStatus())) {
                throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "当前状态不允许支付定金");
            }
        }

        // 4. 生成支付流水号
        String paymentNo = "pay" + LocalDateTime.now().format(PAY_NO_DATE_FMT)
                + RandomUtil.randomNumbers(4);

        // 5. 查询用户 openid
        User user = userMapper.selectById(userId);
        if (user == null || user.getOpenid() == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户信息异常");
        }

        // 6. 构建微信 JSAPI 下单请求
        PrepayRequest request = new PrepayRequest();
        request.setAppid(wechatPayProperties.getAppId());
        request.setMchid(wechatPayProperties.getMchId());
        request.setDescription(payType == PayType.DEPOSIT ? "预订定金" : "用餐消费");
        request.setOutTradeNo(paymentNo);
        request.setNotifyUrl(wechatPayProperties.getNotifyUrl());

        Amount amount = new Amount();
        amount.setTotal((int) payAmount);
        request.setAmount(amount);

        Payer payer = new Payer();
        payer.setOpenid(user.getOpenid());
        request.setPayer(payer);

        PrepayResponse response = jsapiService.prepay(request);
        String prepayId = response.getPrepayId();
        log.info("微信预支付创建成功: paymentNo={}, prepayId={}, amount={}", paymentNo, prepayId, payAmount);

        // 7. 保存支付记录
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setUserId(userId);
        payment.setPaymentNo(paymentNo);
        payment.setOutTradeNo(paymentNo);
        payment.setAmount(payAmount);
        payment.setPayType(payType.getCode());
        payment.setStatus(PayStatus.PENDING.getCode());
        paymentMapper.insert(payment);

        // 8. 生成小程序调起支付参数
        return buildPrepayVO(prepayId, paymentNo);
    }

    // ========================
    // 处理微信支付回调
    // ========================

    @Override
    @Transactional
    public void handleNotify(String serialNo, String timestamp, String nonce,
                             String signature, String body) {
        log.info("收到微信支付回调: serialNo={}, timestamp={}", serialNo, timestamp);

        // 1. 验签 + 解密
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serialNo)
                .timestamp(timestamp)
                .nonce(nonce)
                .signature(signature)
                .body(body)
                .build();

        NotificationParser parser = new NotificationParser(
                (NotificationConfig) wechatPayConfig);
        com.wechat.pay.java.core.notification.Notification notification =
                parser.parse(requestParam,
                        com.wechat.pay.java.core.notification.Notification.class);
        String decryptedData = notification.getPlaintext();
        JSONObject data = JSONUtil.parseObj(decryptedData);

        String outTradeNo = data.getStr("out_trade_no");
        String transactionId = data.getStr("transaction_id");
        String tradeState = data.getStr("trade_state");

        log.info("支付回调解密: outTradeNo={}, transactionId={}, tradeState={}",
                outTradeNo, transactionId, tradeState);

        if (!"SUCCESS".equals(tradeState)) {
            log.warn("支付状态非成功: outTradeNo={}, tradeState={}", outTradeNo, tradeState);
            return;
        }

        // 2. 幂等处理：查询支付记录
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>().eq(Payment::getPaymentNo, outTradeNo)
        );
        if (payment == null) {
            log.error("未找到支付记录: outTradeNo={}", outTradeNo);
            return;
        }
        if (PayStatus.SUCCESS.getCode().equals(payment.getStatus())) {
            log.info("支付记录已处理，跳过: paymentNo={}", outTradeNo);
            return;
        }

        // 3. 更新支付记录
        payment.setWxTransactionId(transactionId);
        payment.setStatus(PayStatus.SUCCESS.getCode());
        payment.setPaidAt(LocalDateTime.now());
        paymentMapper.updateById(payment);

        // 4. 更新订单状态
        Order order = orderMapper.selectById(payment.getOrderId());
        if (order == null) {
            log.error("支付回调找不到关联订单: orderId={}", payment.getOrderId());
            return;
        }

        if (PayType.DEPOSIT.getCode().equals(payment.getPayType())) {
            if (OrderStatus.WAIT_DEPOSIT.getCode().equals(order.getStatus())) {
                order.setStatus(OrderStatus.RESERVED.getCode());
                orderMapper.updateById(order);
                log.info("定金支付成功，订单状态更新: orderNo={}, WAIT_DEPOSIT -> RESERVED",
                        order.getOrderNo());
            }
        }
    }

    // ========================
    // 私有方法
    // ========================

    private PayType determinePayType(Order order, String payTypeCode) {
        if (payTypeCode != null && !payTypeCode.isBlank()) {
            PayType pt = PayType.fromCode(payTypeCode);
            if (pt == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST,
                        "无效的支付类型: " + payTypeCode);
            }
            return pt;
        }
        return OrderType.RESERVATION.getCode().equals(order.getOrderType())
                ? PayType.DEPOSIT : PayType.FULL;
    }

    private PrepayVO buildPrepayVO(String prepayId, String paymentNo) {
        String appId = wechatPayProperties.getAppId();
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = RandomUtil.randomString(32);
        String packageVal = "prepay_id=" + prepayId;

        String signMessage = appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + packageVal + "\n";

        String paySign;
        try {
            PrivateKey privateKey = PemUtil.loadPrivateKeyFromPath(
                    wechatPayProperties.getPrivateKeyPath());
            Signature sign = Signature.getInstance("SHA256withRSA");
            sign.initSign(privateKey);
            sign.update(signMessage.getBytes(StandardCharsets.UTF_8));
            paySign = Base64.getEncoder().encodeToString(sign.sign());
        } catch (Exception e) {
            log.error("微信支付签名生成失败", e);
            throw new BusinessException(ErrorCode.PAYMENT_FAILED, "支付签名生成失败");
        }

        PrepayVO vo = new PrepayVO();
        vo.setPaymentNo(paymentNo);
        vo.setTimeStamp(timeStamp);
        vo.setNonceStr(nonceStr);
        vo.setPackageVal(packageVal);
        vo.setSignType("RSA");
        vo.setPaySign(paySign);
        return vo;
    }
}
