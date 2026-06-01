package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "预订信息")
public class ReservationInfoDTO {

    @NotBlank(message = "预订日期不能为空")
    @Schema(description = "预订日期", example = "2026-06-01", requiredMode = Schema.RequiredMode.REQUIRED)
    private String reservationDate;

    @NotBlank(message = "预订时段不能为空")
    @Schema(description = "预订时段", example = "12:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private String reservationTime;

    @NotBlank(message = "联系人不能为空")
    @Size(max = 64, message = "联系人最长 64 个字符")
    @Schema(description = "联系人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Size(max = 20, message = "联系电话最长 20 个字符")
    @Schema(description = "联系电话", example = "138xxxx8888", requiredMode = Schema.RequiredMode.REQUIRED)
    private String contactPhone;

    @Size(max = 512, message = "预订备注最长 512 个字符")
    @Schema(description = "预订备注")
    private String remark;
}
