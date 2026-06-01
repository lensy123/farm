package com.farmstay.controller;

import com.farmstay.common.Result;
import com.farmstay.dto.CategorySaveRequest;
import com.farmstay.dto.StatusUpdateRequest;
import com.farmstay.service.CategoryService;
import com.farmstay.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商家-分类管理")
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "获取分类列表（含菜品数量）")
    @GetMapping
    public Result<List<CategoryVO>> list() {
        return Result.ok(categoryService.listAdmin());
    }

    @Operation(summary = "新增分类",
            description = "新增后自动清除 Redis 菜单缓存")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody CategorySaveRequest request) {
        categoryService.save(request);
        return Result.ok();
    }

    @Operation(summary = "更新分类",
            description = "修改后自动清除 Redis 菜单缓存")
    @PutMapping("/{id}")
    public Result<Void> update(
            @Parameter(description = "分类ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CategorySaveRequest request) {
        categoryService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除分类",
            description = "分类下有菜品时不允许删除。删除后清除 Redis 菜单缓存")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "分类ID", required = true) @PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "切换分类启用/禁用状态",
            description = "禁用后该分类及菜品不会出现在用户端菜单中。清除 Redis 菜单缓存")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "分类ID", required = true) @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        categoryService.updateStatus(id, request.getStatus());
        return Result.ok();
    }

    @Operation(summary = "批量更新分类排序",
            description = "传入 [{id, sort}, ...] 批量更新分类排序值。清除 Redis 菜单缓存")
    @PutMapping("/sort")
    public Result<Void> batchSort(@Valid @RequestBody com.farmstay.dto.BatchSortDTO dto) {
        categoryService.batchSort(dto.getItems());
        return Result.ok();
    }
}
