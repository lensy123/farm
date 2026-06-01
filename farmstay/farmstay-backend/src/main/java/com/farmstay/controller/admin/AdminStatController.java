package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.service.StatService;
import com.farmstay.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Tag(name = "商家-数据统计")
@RestController
@RequestMapping("/api/admin/stat")
@RequiredArgsConstructor
public class AdminStatController {

    private final StatService statService;

    @Operation(summary = "经营概览",
            description = "返回今日/本周/本月的营业额和订单数。缓存 TTL 5 分钟。"
                    + "只统计状态为 COMPLETED 或 SETTLED 的订单。")
    @GetMapping("/overview")
    public Result<StatOverviewVO> overview() {
        return Result.ok(statService.getOverview());
    }

    @Operation(summary = "营业额趋势",
            description = "返回日期列表和对应营业额列表，用于折线图展示。无订单的日期填充 0。")
    @GetMapping("/trend")
    public Result<StatTrendVO> trend(
            @Parameter(description = "时间范围：week=最近7天，month=最近30天，year=最近12个月",
                    example = "week")
            @RequestParam(defaultValue = "week") String type) {
        return Result.ok(statService.getTrend(type));
    }

    @Operation(summary = "热门菜品 TOP10",
            description = "统计指定天数内销量最高的 10 个菜品。缓存 TTL 30 分钟。"
                    + "只统计已完成或已结账订单中的菜品。")
    @GetMapping("/hot-dishes")
    public Result<List<HotDishVO>> hotDishes(
            @Parameter(description = "统计天数：7/30/90", example = "7")
            @RequestParam(defaultValue = "7") int days) {
        return Result.ok(statService.getHotDishes(days));
    }

    @Operation(summary = "订单状态分布",
            description = "返回各状态下订单的数量分布，用于饼图或柱状图展示。不缓存，实时查询。")
    @GetMapping("/order-status")
    public Result<List<OrderStatusStatVO>> orderStatus() {
        return Result.ok(statService.getOrderStatusDistribution());
    }

    @Operation(summary = "导出营业数据为 CSV",
            description = "导出指定日期范围内的营业数据报表（日期、订单数、营业额、预订数、到店数）。CSV 格式，Excel 可直接打开。")
    @GetMapping("/export")
    public void export(
            @Parameter(description = "开始日期，格式 yyyy-MM-dd", required = true) @RequestParam String startDate,
            @Parameter(description = "结束日期，格式 yyyy-MM-dd", required = true) @RequestParam String endDate,
            HttpServletResponse response) throws IOException {
        List<StatExportVO> data = statService.exportStat(startDate, endDate);

        String filename = "stat_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8)
                        .replace("+", "%20"));

        // BOM for Excel UTF-8 recognition
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        PrintWriter writer = response.getWriter();
        writer.println(StatExportVO.csvHeader());
        for (StatExportVO row : data) {
            writer.println(row.toCsvRow());
        }
        writer.flush();

        log.info("导出营业数据: startDate={}, endDate={}, rows={}", startDate, endDate, data.size());
    }
}
