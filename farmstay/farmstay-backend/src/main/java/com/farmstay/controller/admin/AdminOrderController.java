package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.dto.OrderStatusActionDTO;
import com.farmstay.service.AdminOrderService;
import com.farmstay.service.StatService;
import com.farmstay.vo.OrderListVO;
import com.farmstay.vo.OrderStatusStatVO;
import com.farmstay.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商家-订单管理")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;
    private final StatService statService;

    @Operation(summary = "获取订单列表",
            description = "分页查询所有订单，支持按状态/类型/日期/关键词筛选")
    @GetMapping
    public Result<List<OrderListVO>> list(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数", example = "20") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "订单状态筛选") @RequestParam(required = false) String status,
            @Parameter(description = "订单类型筛选：reservation/dine_in") @RequestParam(required = false) String orderType,
            @Parameter(description = "开始日期，格式 yyyy-MM-dd") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期，格式 yyyy-MM-dd") @RequestParam(required = false) String endDate,
            @Parameter(description = "关键词搜索（订单号或用户ID）") @RequestParam(required = false) String keyword) {
        return Result.ok(adminOrderService.pageOrders(page, pageSize, status, orderType,
                startDate, endDate, keyword));
    }

    @Operation(summary = "各状态订单数量统计",
            description = "返回各状态下订单的数量，用于后台首页角标。缓存 TTL 1 分钟。")
    @GetMapping("/count-by-status")
    public Result<List<OrderStatusStatVO>> countByStatus() {
        return Result.ok(statService.getOrderStatusDistribution());
    }

    @Operation(summary = "获取订单详情",
            description = "含用户信息、订单明细、预订信息、支付记录")
    @GetMapping("/{orderNo}")
    public Result<OrderVO> detail(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo) {
        return Result.ok(adminOrderService.getOrderDetail(orderNo));
    }

    @Operation(summary = "订单状态操作",
            description = "对订单执行状态流转操作。支持：accept(接单)/ready(待上菜)/complete(完成)/settle(结账)/arrive(到店)/cancel(取消)")
    @PutMapping("/{orderNo}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo,
            @Valid @RequestBody OrderStatusActionDTO dto) {
        adminOrderService.performAction(orderNo, dto);
        return Result.ok();
    }

    @Operation(summary = "商家取消订单",
            description = "商家主动取消订单，订单状态变更为 CANCELLED")
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        OrderStatusActionDTO dto = new OrderStatusActionDTO();
        dto.setAction("cancel");
        dto.setReason(reason);
        adminOrderService.performAction(orderNo, dto);
        return Result.ok();
    }
}
