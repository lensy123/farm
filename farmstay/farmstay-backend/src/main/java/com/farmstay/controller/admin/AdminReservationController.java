package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.service.AdminReservationService;
import com.farmstay.vo.ReservationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "商家-预订管理")
@RestController
@RequestMapping("/api/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final AdminReservationService adminReservationService;

    @Operation(summary = "获取预订列表",
            description = "分页查询所有预订记录，支持按日期和订单状态筛选")
    @GetMapping
    public Result<List<ReservationVO>> list(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数", example = "20") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "预订日期筛选，格式 yyyy-MM-dd") @RequestParam(required = false) String date,
            @Parameter(description = "订单状态筛选") @RequestParam(required = false) String status) {
        return Result.ok(adminReservationService.pageReservations(page, pageSize, date, status));
    }

    @Operation(summary = "确认到店",
            description = "将预订订单状态从 RESERVED 变更为 ARRIVED")
    @PutMapping("/{orderNo}/arrive")
    public Result<Void> confirmArrive(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo) {
        adminReservationService.confirmArrive(orderNo);
        return Result.ok();
    }

    @Operation(summary = "取消预订",
            description = "将预订订单状态变更为 CANCELLED")
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo,
            @RequestBody Map<String, String> body) {
        String reason = body != null ? body.getOrDefault("reason", "") : "";
        adminReservationService.cancelReservation(orderNo, reason);
        return Result.ok();
    }

    @Operation(summary = "预订日历",
            description = "按月份查询每天的预订数量，用于日历组件展示。无预订的日期返回 0。")
    @GetMapping("/calendar")
    public Result<Map<String, Integer>> calendar(
            @Parameter(description = "年份", required = true, example = "2026") @RequestParam int year,
            @Parameter(description = "月份", required = true, example = "6") @RequestParam int month) {
        return Result.ok(adminReservationService.getCalendar(year, month));
    }
}
