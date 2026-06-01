package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "支付记录")
public class PaymentVO {

    @Schema(description = "支付记录ID")
    private Long id;

    @Schema(description = "内部支付流水号")
    private String paymentNo;

    @Schema(description = "支付金额（分）")
    private Long amount;

    @Schema(description = "支付类型：deposit=定金，full=全款，balance=尾款")
    private String payType;

    @Schema(description = "支付状态：pending=待支付，success=已支付，failed=支付失败，refunded=已退款")
    private String status;

    @Schema(description = "支付时间")
    private String paidAt;
}
