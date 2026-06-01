package com.farmstay.controller.user;

import com.farmstay.common.Result;
import com.farmstay.common.context.UserContext;
import com.farmstay.dto.ReviewDTO;
import com.farmstay.service.ReviewService;
import com.farmstay.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户-评价")
@RestController
@RequestMapping("/api/user/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "提交评价",
            description = "订单完成后可对订单中的菜品进行批量评价。同一订单不能重复评价。图片最多9张。")
    @PostMapping
    public Result<Void> submit(@Valid @RequestBody ReviewDTO dto) {
        Long userId = UserContext.getUserId();
        reviewService.submit(userId, dto);
        return Result.ok();
    }

    @Operation(summary = "我的评价列表",
            description = "分页查询当前用户的评价记录，关联菜品名称和图片")
    @GetMapping
    public Result<List<ReviewVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = UserContext.getUserId();
        return Result.ok(reviewService.pageUserReviews(userId, page, pageSize).getRecords());
    }

    @Operation(summary = "菜品评价列表",
            description = "分页查询某菜品的所有已显示评价，用于菜品详情页展示")
    @GetMapping("/dish/{dishId}")
    public Result<List<ReviewVO>> dishReviews(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long dishId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(reviewService.pageDishReviews(dishId, page, pageSize).getRecords());
    }
}
