package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.dto.BatchStatusDTO;
import com.farmstay.dto.DishSaveDTO;
import com.farmstay.dto.StatusUpdateRequest;
import com.farmstay.service.DishService;
import com.farmstay.vo.DishVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商家-菜品管理")
@RestController
@RequestMapping("/api/admin/dishes")
@RequiredArgsConstructor
public class AdminDishController {

    private final DishService dishService;

    @Operation(summary = "获取菜品列表（可选按分类筛选）")
    @GetMapping
    public Result<List<DishVO>> list(
            @Parameter(description = "分类ID，不传则查询全部") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数", example = "20") @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(dishService.listByCategory(categoryId, page, pageSize));
    }

    @Operation(summary = "新增菜品",
            description = "新增后自动清除 Redis 菜单缓存")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody DishSaveDTO dto) {
        dishService.save(dto);
        return Result.ok();
    }

    @Operation(summary = "更新菜品",
            description = "修改后自动清除 Redis 菜单缓存")
    @PutMapping("/{id}")
    public Result<Void> update(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long id,
            @Valid @RequestBody DishSaveDTO dto) {
        dishService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除菜品",
            description = "删除菜品记录。清除 Redis 菜单缓存")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long id) {
        dishService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "切换菜品上下架状态",
            description = "下架后用户端不显示该菜品。清除 Redis 菜单缓存")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        dishService.updateStatus(id, request.getStatus());
        return Result.ok();
    }

    @Operation(summary = "切换招牌推荐状态",
            description = "切换菜品的 is_recommended 字段（0↔1）。清除 Redis 菜单缓存")
    @PutMapping("/{id}/recommend")
    public Result<Void> toggleRecommended(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long id) {
        dishService.toggleRecommended(id);
        return Result.ok();
    }

    @Operation(summary = "批量上下架菜品",
            description = "批量修改菜品上架/下架状态。操作成功后清除 Redis 菜单缓存")
    @PutMapping("/batch-status")
    public Result<Void> batchStatus(@Valid @RequestBody BatchStatusDTO dto) {
        dishService.batchUpdateStatus(dto.getIds(), dto.getStatus());
        return Result.ok();
    }
}
