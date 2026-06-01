package com.farmstay.controller;

import cn.hutool.json.JSONUtil;
import com.farmstay.common.Result;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.dto.WxLoginRequest;
import com.farmstay.entity.Banner;
import com.farmstay.service.BannerService;
import com.farmstay.service.CategoryService;
import com.farmstay.service.SystemConfigService;
import com.farmstay.service.UserService;
import com.farmstay.vo.CategoryVO;
import com.farmstay.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/common")
@RequiredArgsConstructor
public class CommonController {

    private final CategoryService categoryService;
    private final UserService userService;
    private final BannerService bannerService;
    private final SystemConfigService systemConfigService;
    private final StringRedisTemplate stringRedisTemplate;

    private static final long PUBLIC_CONFIG_CACHE_TTL = 10;

    // ========================
    // 微信登录
    // ========================

    @Tag(name = "公共-微信登录")
    @Operation(summary = "微信登录",
            description = "微信小程序调用 wx.login() 获取 code，传给后端换取 JWT Token。新用户自动注册。")
    @PostMapping("/login/wechat")
    public Result<LoginVO> wxLogin(@Valid @RequestBody WxLoginRequest request) {
        LoginVO loginVO = userService.wxLogin(request);
        return Result.ok(loginVO);
    }

    // ========================
    // 首页
    // ========================

    @Tag(name = "公共-首页")
    @Operation(summary = "获取首页 Banner 列表",
            description = "返回 status=1 的 Banner，按 sort 升序。优先读 Redis 缓存（Key: farmstay:banner:list，TTL 2h）")
    @GetMapping("/banners")
    public Result<List<Banner>> getBanners() {
        return Result.ok(bannerService.listEnabled());
    }

    @Tag(name = "公共-首页")
    @Operation(summary = "获取启用的分类及菜品列表（完整菜单）",
            description = "首页菜单数据接口，返回所有启用分类及其下上架的菜品。使用 Redis 缓存（Key: farmstay:menu:categories + farmstay:menu:dishes:{categoryId}，TTL 1h）")
    @GetMapping("/menu")
    public Result<List<CategoryVO>> getMenu() {
        List<CategoryVO> list = categoryService.listEnabledWithDishes();
        return Result.ok(list);
    }

    @Tag(name = "公共-首页")
    @Operation(summary = "获取公开系统配置",
            description = "返回前端需要的公开配置项（deposit_rule、business_hours、announcement 等），不含密钥等敏感信息。缓存 TTL 10 分钟")
    @GetMapping("/config")
    public Result<Map<String, String>> getPublicConfig() {
        String cacheKey = "farmstay:config:public";
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return Result.ok(JSONUtil.toBean(cached, Map.class));
        }
        Map<String, String> configs = systemConfigService.getPublic();
        stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(configs),
                PUBLIC_CONFIG_CACHE_TTL, TimeUnit.MINUTES);
        return Result.ok(configs);
    }

    // ========================
    // 旧版路径兼容
    // ========================

    @Tag(name = "公共-首页")
    @Operation(summary = "获取启用的分类及菜品列表（已废弃，请使用 /menu）",
            description = "保留此接口以兼容旧版小程序。新开发请使用 GET /api/common/menu")
    @GetMapping("/categories")
    public Result<List<CategoryVO>> getCategories() {
        return getMenu();
    }
}
