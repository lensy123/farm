package com.farmstay.controller.user;

import com.farmstay.common.Result;
import com.farmstay.common.context.UserContext;
import com.farmstay.dto.CreatePayDTO;
import com.farmstay.dto.PlaceOrderDTO;
import com.farmstay.service.OrderService;
import com.farmstay.service.PaymentService;
import com.farmstay.vo.OrderListVO;
import com.farmstay.vo.OrderVO;
import com.farmstay.vo.PrepayVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户-订单")
@RestController
@RequestMapping("/api/user/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    @Operation(summary = "提交订单",
            description = "提交订单：校验菜品 → 计算金额 → 生成订单号 → 写入订单/明细/预订 → 清空购物车。orderType=reservation 时 reservation 字段必填。")
    @PostMapping
    public Result<OrderVO> placeOrder(@Valid @RequestBody PlaceOrderDTO dto) {
        Long userId = UserContext.getUserId();
        OrderVO orderVO = orderService.placeOrder(userId, dto);
        return Result.ok(orderVO);
    }

    @Operation(summary = "我的订单列表",
            description = "分页查询当前用户的订单列表，可按状态筛选")
    @GetMapping
    public Result<List<OrderListVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "订单状态筛选") @RequestParam(required = false) String status) {
        Long userId = UserContext.getUserId();
        return Result.ok(orderService.pageUserOrders(userId, page, pageSize, status));
    }

    @Operation(summary = "订单详情",
            description = "查询订单详情，包含订单明细、预订信息、支付记录")
    @GetMapping("/{orderNo}")
    public Result<OrderVO> detail(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo) {
        Long userId = UserContext.getUserId();
        return Result.ok(orderService.getOrderDetail(userId, orderNo));
    }

    @Operation(summary = "取消订单",
            description = "用户主动取消订单。提前预订 WAIT_DEPOSIT / RESERVED 可取消；到店点餐 PENDING 可取消。RESERVED 状态取消需后续处理退款。")
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        Long userId = UserContext.getUserId();
        orderService.cancelOrder(userId, orderNo, reason);
        return Result.ok();
    }

    @Operation(summary = "发起支付",
            description = "对指定订单发起微信支付，返回小程序调起支付所需的参数")
    @PostMapping("/{orderNo}/pay")
    public Result<PrepayVO> pay(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo) {
        Long userId = UserContext.getUserId();
        CreatePayDTO dto = new CreatePayDTO();
        dto.setOrderNo(orderNo);
        return Result.ok(paymentService.createPrepay(userId, dto));
    }

    @Operation(summary = "再次下单",
            description = "将原订单中的菜品复制到购物车。已下架菜品自动跳过。全部菜品下架时返回错误。")
    @PostMapping("/{orderNo}/reorder")
    public Result<Void> reorder(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo) {
        Long userId = UserContext.getUserId();
        orderService.reorder(userId, orderNo);
        return Result.ok();
    }
}
