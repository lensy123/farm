package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "商家-系统配置")
@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
public class AdminConfigController {

    private final SystemConfigService systemConfigService;

    @Operation(summary = "获取所有系统配置",
            description = "返回 key-value 格式的系统配置项，包括定金规则、营业时间、店铺信息等")
    @GetMapping
    public Result<Map<String, String>> getAll() {
        return Result.ok(systemConfigService.getAll());
    }

    @Operation(summary = "批量更新系统配置",
            description = "传入 key-value map 批量更新系统配置项。只更新传入的 key，未传入的保持不变")
    @PutMapping
    public Result<Void> updateAll(@RequestBody Map<String, String> configs) {
        systemConfigService.updateAll(configs);
        return Result.ok();
    }
}
