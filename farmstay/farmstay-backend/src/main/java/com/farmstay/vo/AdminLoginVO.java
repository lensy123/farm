package com.farmstay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "管理员登录响应")
public class AdminLoginVO {

    @Schema(description = "JWT Token")
    private String token;

    @Schema(description = "管理员昵称")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatar;
}
