package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "登录响应")
public class LoginVO {

    @Schema(description = "JWT Token（有效期 7 天）")
    private String token;

    @Schema(description = "用户信息")
    private UserVO userInfo;
}
