package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "桌位信息")
public class TableVO {

    @Schema(description = "桌位ID")
    private Long id;

    @Schema(description = "桌号")
    private String tableNo;

    @Schema(description = "建议容纳人数")
    private Integer capacity;

    @Schema(description = "区域")
    private String area;

    @Schema(description = "状态：1=空闲，0=用餐中，-1=停用")
    private Integer status;

    @Schema(description = "桌位二维码URL")
    private String qrCode;

    @Schema(description = "排序值")
    private Integer sort;

    @Schema(description = "创建时间")
    private String createdAt;
}
