package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "微信登录请求")
public class WxLoginRequest {

    @NotBlank(message = "微信 code 不能为空")
    @Schema(description = "wx.login() 返回的临时 code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "wx.getPhoneNumber() 返回的加密手机号数据（可选）")
    private String phoneCode;
}
