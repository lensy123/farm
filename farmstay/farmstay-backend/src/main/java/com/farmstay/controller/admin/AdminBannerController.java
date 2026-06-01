package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.dto.BannerSaveDTO;
import com.farmstay.dto.BatchSortDTO;
import com.farmstay.dto.StatusUpdateRequest;
import com.farmstay.entity.Banner;
import com.farmstay.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.List;

@Tag(name = "商家-Banner管理")
@RestController
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "获取 Banner 列表",
            description = "获取所有 Banner（含禁用），按 sort 排序")
    @GetMapping
    public Result<List<Banner>> list() {
        return Result.ok(bannerService.listAll());
    }

    @Operation(summary = "新增 Banner",
            description = "新增后自动清除 Redis 缓存")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody BannerSaveDTO dto) {
        bannerService.save(dto);
        return Result.ok();
    }

    @Operation(summary = "更新 Banner",
            description = "修改后自动清除 Redis 缓存")
    @PutMapping("/{id}")
    public Result<Void> update(
            @Parameter(description = "Banner ID", required = true) @PathVariable Long id,
            @Valid @RequestBody BannerSaveDTO dto) {
        bannerService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除 Banner",
            description = "删除后自动清除 Redis 缓存")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "Banner ID", required = true) @PathVariable Long id) {
        bannerService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "切换 Banner 启用/禁用状态",
            description = "禁用后用户端不显示该 Banner。清除 Redis 缓存")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "Banner ID", required = true) @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        bannerService.updateStatus(id, request.getStatus());
        return Result.ok();
    }

    @Operation(summary = "批量更新 Banner 排序",
            description = "传入 [{id, sort}, ...] 批量更新排序值。清除 Redis 缓存")
    @PutMapping("/sort")
    public Result<Void> batchSort(@Valid @RequestBody BatchSortDTO dto) {
        bannerService.batchSort(dto.getItems());
        return Result.ok();
    }
}
