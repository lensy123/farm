package com.farmstay.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "cos")
public class CosProperties {

    /** 腾讯云 SecretId */
    private String secretId;

    /** 腾讯云 SecretKey */
    private String secretKey;

    /** COS 地域，如 ap-guangzhou */
    private String region;

    /** 存储桶名称 */
    private String bucket;

    /** 访问域名，如 https://farmstay.cos.ap-guangzhou.myqcloud.com */
    private String baseUrl;
}
