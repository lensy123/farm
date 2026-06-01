package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "用户信息更新请求")
public class UserProfileUpdateRequest {

    @Size(max = 64, message = "昵称最长 64 个字符")
    @Schema(description = "用户昵称")
    private String nickname;

    @Size(max = 512, message = "头像 URL 最长 512 个字符")
    @Schema(description = "头像 URL")
    private String avatar;
}
