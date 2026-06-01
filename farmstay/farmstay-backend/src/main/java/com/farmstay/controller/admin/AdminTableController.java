package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.dto.StatusUpdateRequest;
import com.farmstay.dto.TableDTO;
import com.farmstay.service.TableService;
import com.farmstay.vo.TableVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商家-桌位管理")
@RestController
@RequestMapping("/api/admin/tables")
@RequiredArgsConstructor
public class AdminTableController {

    private final TableService tableService;

    @Operation(summary = "获取桌位列表",
            description = "支持按区域、状态、最小容量筛选，按区域+排序值升序")
    @GetMapping
    public Result<List<TableVO>> list(
            @Parameter(description = "区域筛选") @RequestParam(required = false) String area,
            @Parameter(description = "状态筛选") @RequestParam(required = false) Integer status,
            @Parameter(description = "最小容纳人数") @RequestParam(required = false) Integer minCapacity) {
        return Result.ok(tableService.list(area, status, minCapacity));
    }

    @Operation(summary = "新增桌位",
            description = "桌号（tableNo）必须唯一，重复会返回错误码 1015")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody TableDTO dto) {
        tableService.save(dto);
        return Result.ok();
    }

    @Operation(summary = "修改桌位",
            description = "不允许修改桌号，仅更新容纳人数、区域、排序值")
    @PutMapping("/{id}")
    public Result<Void> update(
            @Parameter(description = "桌位 ID", required = true) @PathVariable Long id,
            @Valid @RequestBody TableDTO dto) {
        tableService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除桌位",
            description = "校验无进行中订单才可删除，否则返回错误码 1016")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "桌位 ID", required = true) @PathVariable Long id) {
        tableService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "切换桌位状态",
            description = "切换桌位启用/禁用状态（1=空闲，0=用餐中，-1=停用）")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "桌位 ID", required = true) @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        tableService.updateStatus(id, request.getStatus());
        return Result.ok();
    }

    @Operation(summary = "生成桌位小程序码",
            description = "调用微信 getUnlimitedQRCode 接口生成小程序码，上传至 COS 并更新桌位记录。场景值格式：tableId={id}")
    @PostMapping("/{id}/qrcode")
    public Result<String> generateQrCode(
            @Parameter(description = "桌位 ID", required = true) @PathVariable Long id) {
        return Result.ok(tableService.generateQrCode(id));
    }
}
