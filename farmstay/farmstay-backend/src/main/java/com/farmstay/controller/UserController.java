package com.farmstay.controller;

import com.farmstay.common.Result;
import com.farmstay.common.context.UserContext;
import com.farmstay.dto.UserProfileUpdateRequest;
import com.farmstay.service.DishService;
import com.farmstay.service.UserService;
import com.farmstay.vo.DishDetailVO;
import com.farmstay.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户-个人中心")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final DishService dishService;

    @Operation(summary = "获取个人信息")
    @GetMapping("/profile")
    public Result<UserVO> getProfile() {
        Long userId = UserContext.getUserId();
        return Result.ok(userService.getProfile(userId));
    }

    @Operation(summary = "更新个人信息",
            description = "可更新昵称、头像。不传的字段保持原值不变")
    @PutMapping("/profile")
    public Result<Void> updateProfile(
            @Parameter(description = "用户信息") @Valid @RequestBody UserProfileUpdateRequest request) {
        Long userId = UserContext.getUserId();
        userService.updateProfile(userId, request);
        return Result.ok();
    }

    @Operation(summary = "获取菜品详情",
            description = "返回菜品完整信息，含平均评分和评价数量摘要")
    @GetMapping("/dishes/{id}")
    public Result<DishDetailVO> getDishDetail(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long id) {
        return Result.ok(dishService.getDetail(id));
    }
}
