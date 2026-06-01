package com.farmstay.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "wechat.pay")
public class WechatPayProperties {

    /** 小程序 AppID */
    private String appId;

    /** 微信支付商户号 */
    private String mchId;

    /** API v3 密钥（32位，用于回调解密） */
    private String apiV3Key;

    /** 商户私钥文件路径（PEM 格式） */
    private String privateKeyPath;

    /** 商户证书序列号 */
    private String merchantSerialNumber;

    /** 支付结果回调通知 URL */
    private String notifyUrl;
}
