package com.farmstay.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "修改购物车数量请求")
public class CartUpdateDTO {

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量（<= 0 时自动删除该条记录）", example = "2")
    private Integer quantity;
}
