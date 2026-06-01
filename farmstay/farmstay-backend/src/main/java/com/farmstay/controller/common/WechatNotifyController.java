package com.farmstay.controller.common;

import com.farmstay.common.annotation.SkipAuth;
import com.farmstay.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Tag(name = "公共-微信支付回调")
@RestController
@RequestMapping("/api/common/payment")
@RequiredArgsConstructor
public class WechatNotifyController {

    private final PaymentService paymentService;

    @SkipAuth
    @Operation(summary = "微信支付结果回调通知",
            description = "微信支付完成后异步通知。不需要 JWT 认证，通过微信签名验证确保安全性。"
                    + "无论处理成功或失败，都返回 HTTP 200 + {\"code\":\"SUCCESS\"}，避免微信重复推送。")
    @PostMapping("/notify")
    public Map<String, String> notify(HttpServletRequest request) {
        try {
            // 读取请求头和请求体
            String serialNo = request.getHeader("Wechatpay-Serial");
            String timestamp = request.getHeader("Wechatpay-Timestamp");
            String nonce = request.getHeader("Wechatpay-Nonce");
            String signature = request.getHeader("Wechatpay-Signature");

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }

            log.info("收到微信支付回调: serialNo={}, timestamp={}", serialNo, timestamp);
            paymentService.handleNotify(serialNo, timestamp, nonce, signature, body.toString());
        } catch (Exception e) {
            log.error("微信支付回调处理异常", e);
            // 即使处理失败也返回 SUCCESS，防止微信重复推送
        }

        Map<String, String> result = new HashMap<>();
        result.put("code", "SUCCESS");
        result.put("message", "OK");
        return result;
    }
}
