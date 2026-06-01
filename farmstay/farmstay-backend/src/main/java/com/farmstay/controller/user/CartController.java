package com.farmstay.controller.user;

import com.farmstay.common.Result;
import com.farmstay.common.context.UserContext;
import com.farmstay.dto.CartAddDTO;
import com.farmstay.dto.CartUpdateDTO;
import com.farmstay.service.CartService;
import com.farmstay.vo.CartVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户-购物车")
@RestController
@RequestMapping("/api/user/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "查询购物车列表",
            description = "按 orderType 查询当前用户的购物车，实时关联菜品信息并计算总金额")
    @GetMapping
    public Result<CartVO> list(
            @Parameter(description = "用餐方式", required = true)
            @RequestParam String orderType) {
        Long userId = UserContext.getUserId();
        return Result.ok(cartService.list(userId, orderType));
    }

    @Operation(summary = "加入购物车",
            description = "同一菜品 + 同一用餐方式已存在时自动累加数量。加入前校验菜品是否上架")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto) {
        Long userId = UserContext.getUserId();
        cartService.add(userId, dto);
        return Result.ok();
    }

    @Operation(summary = "修改购物车数量",
            description = "quantity <= 0 时自动删除该条记录")
    @PutMapping("/{id}")
    public Result<Void> updateQuantity(
            @Parameter(description = "购物车记录ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CartUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        cartService.updateQuantity(userId, id, dto.getQuantity());
        return Result.ok();
    }

    @Operation(summary = "删除购物车单条记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteItem(
            @Parameter(description = "购物车记录ID", required = true) @PathVariable Long id) {
        Long userId = UserContext.getUserId();
        cartService.deleteItem(userId, id);
        return Result.ok();
    }

    @Operation(summary = "清空购物车",
            description = "按用餐方式清空当前用户的所有购物车记录")
    @DeleteMapping
    public Result<Void> clear(
            @Parameter(description = "用餐方式", required = true)
            @RequestParam String orderType) {
        Long userId = UserContext.getUserId();
        cartService.clear(userId, orderType);
        return Result.ok();
    }
}
