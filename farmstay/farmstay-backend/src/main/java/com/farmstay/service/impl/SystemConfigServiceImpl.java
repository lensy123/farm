package com.farmstay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.entity.SystemConfig;
import com.farmstay.mapper.SystemConfigMapper;
import com.farmstay.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;

    @Override
    public Map<String, String> getAll() {
        List<SystemConfig> configs = systemConfigMapper.selectList(null);
        Map<String, String> map = new HashMap<>();
        for (SystemConfig config : configs) {
            map.put(config.getConfigKey(), config.getConfigValue());
        }
        return map;
    }

    /** 公开配置白名单：只有这些 key 会暴露给前端 */
    private static final Set<String> PUBLIC_KEYS = Set.of(
            "deposit_rule", "business_hours", "announcement",
            "shop_name", "shop_address", "shop_phone", "shop_logo"
    );

    @Override
    public Map<String, String> getPublic() {
        List<SystemConfig> configs = systemConfigMapper.selectList(null);
        Map<String, String> map = new HashMap<>();
        for (SystemConfig config : configs) {
            if (PUBLIC_KEYS.contains(config.getConfigKey())) {
                map.put(config.getConfigKey(), config.getConfigValue());
            }
        }
        return map;
    }

    @Override
    @Transactional
    public void updateAll(Map<String, String> configs) {
        for (var entry : configs.entrySet()) {
            SystemConfig config = systemConfigMapper.selectOne(
                    new LambdaQueryWrapper<SystemConfig>()
                            .eq(SystemConfig::getConfigKey, entry.getKey())
            );
            if (config != null) {
                config.setConfigValue(entry.getValue());
                systemConfigMapper.updateById(config);
            }
        }
        log.info("批量更新系统配置: keys={}", configs.keySet());
    }
}
