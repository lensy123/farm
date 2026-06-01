package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.dto.StatusUpdateRequest;
import com.farmstay.service.ReviewService;
import com.farmstay.vo.DishRatingVO;
import com.farmstay.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商家-评价管理")
@RestController
@RequestMapping("/api/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "评价列表",
            description = "分页查询所有评价，支持按菜品ID和显示状态筛选")
    @GetMapping
    public Result<List<ReviewVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "菜品ID筛选") @RequestParam(required = false) Long dishId,
            @Parameter(description = "状态筛选：1=显示，0=隐藏") @RequestParam(required = false) Integer status) {
        return Result.ok(reviewService.pageAdminReviews(page, pageSize, dishId, status).getRecords());
    }

    @Operation(summary = "切换评价显示/隐藏",
            description = "隐藏违规评价或恢复显示。操作后清除对应菜品的评分缓存。")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "评价ID", required = true) @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        reviewService.updateStatus(id, request.getStatus());
        return Result.ok();
    }

    @Operation(summary = "删除评价",
            description = "软删除评价（status=0），删除后清除对应菜品的评分缓存")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "评价ID", required = true) @PathVariable Long id) {
        reviewService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "菜品评分统计",
            description = "按菜品分组统计平均评分、评价数量、1~5星分布。不缓存，实时查询。")
    @GetMapping("/dish-rating")
    public Result<List<DishRatingVO>> dishRatings() {
        return Result.ok(reviewService.getDishRatings());
    }
}
