package com.farmstay.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** JWT 签名密钥（HMAC-SHA256） */
    private String secret = "change-me-in-production-please";

    /** Token 过期天数，默认 7 天 */
    private int expirationDays = 7;
}
