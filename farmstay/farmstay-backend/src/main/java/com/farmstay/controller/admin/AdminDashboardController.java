package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.service.StatService;
import com.farmstay.vo.HotDishVO;
import com.farmstay.vo.StatOverviewVO;
import com.farmstay.vo.StatTrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仪表盘接口（对应 OpenAPI 规范路径 /api/admin/dashboard/*）
 * 所有方法直接委托给 StatService，与 /api/admin/stat/* 功能一致。
 */
@Tag(name = "商家-仪表盘")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final StatService statService;

    @Operation(summary = "今日经营概览",
            description = "返回今日营业额和订单数。缓存 TTL 5 分钟。")
    @GetMapping("/today")
    public Result<StatOverviewVO> today() {
        return Result.ok(statService.getOverview());
    }

    @Operation(summary = "营收/订单趋势",
            description = "返回日期列表和对应营业额/订单数，支持 week/month/year")
    @GetMapping("/trend")
    public Result<StatTrendVO> trend(
            @Parameter(description = "时间范围：week/month/year", example = "week")
            @RequestParam(defaultValue = "week") String type) {
        return Result.ok(statService.getTrend(type));
    }

    @Operation(summary = "菜品销量排行",
            description = "统计指定天数内销量最高的菜品")
    @GetMapping("/dish-ranking")
    public Result<List<HotDishVO>> dishRanking(
            @Parameter(description = "统计天数", example = "7")
            @RequestParam(defaultValue = "7") int days) {
        return Result.ok(statService.getHotDishes(days));
    }
}
