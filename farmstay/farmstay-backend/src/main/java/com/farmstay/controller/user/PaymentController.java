package com.farmstay.controller.user;

import com.farmstay.common.Result;
import com.farmstay.common.context.UserContext;
import com.farmstay.dto.CreatePayDTO;
import com.farmstay.service.PaymentService;
import com.farmstay.vo.PrepayVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户-支付")
@RestController
@RequestMapping("/api/user/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "发起支付",
            description = "创建微信预支付订单，返回小程序调起支付所需的参数（timeStamp / nonceStr / package / signType / paySign）。"
                    + "payType 不传时自动根据订单类型判断（预订=定金，到店=全款）")
    @PostMapping("/prepay")
    public Result<PrepayVO> createPrepay(@Valid @RequestBody CreatePayDTO dto) {
        Long userId = UserContext.getUserId();
        return Result.ok(paymentService.createPrepay(userId, dto));
    }
}
