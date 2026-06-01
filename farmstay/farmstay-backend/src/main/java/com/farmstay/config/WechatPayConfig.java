package com.farmstay.config;

import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.config.properties.WechatPayProperties;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.util.PemUtil;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.PrivateKey;

@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(name = "wechat.pay.enabled", havingValue = "true", matchIfMissing = true)
public class WechatPayConfig {

    private final WechatPayProperties wechatPayProperties;

    @Bean
    public Config wechatPayMerchantConfig() {
        try {
            PrivateKey privateKey = PemUtil.loadPrivateKeyFromPath(
                    wechatPayProperties.getPrivateKeyPath());

            return new RSAAutoCertificateConfig.Builder()
                    .merchantId(wechatPayProperties.getMchId())
                    .privateKey(privateKey)
                    .merchantSerialNumber(wechatPayProperties.getMerchantSerialNumber())
                    .apiV3Key(wechatPayProperties.getApiV3Key())
                    .build();
        } catch (Exception e) {
            log.error("微信支付商户私钥加载失败: {}", wechatPayProperties.getPrivateKeyPath(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "微信支付配置错误：私钥文件加载失败");
        }
    }

    @Bean
    public JsapiService jsapiService(Config config) {
        return new JsapiService.Builder().config(config).build();
    }

    @Bean
    public JsapiServiceExtension jsapiServiceExtension(Config config) {
        return new JsapiServiceExtension.Builder().config(config).build();
    }
}
