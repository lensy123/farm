package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "小程序调起支付参数")
public class PrepayVO {

    @Schema(description = "支付流水号")
    private String paymentNo;

    @Schema(description = "微信支付 - 时间戳（秒）")
    @JsonProperty("timeStamp")
    private String timeStamp;

    @Schema(description = "微信支付 - 随机字符串")
    @JsonProperty("nonceStr")
    private String nonceStr;

    @Schema(description = "微信支付 - 订单详情扩展字符串，格式 prepay_id=xxx")
    @JsonProperty("package")
    private String packageVal;

    @Schema(description = "微信支付 - 签名类型，固定 RSA")
    @JsonProperty("signType")
    private String signType;

    @Schema(description = "微信支付 - 签名")
    @JsonProperty("paySign")
    private String paySign;
}
