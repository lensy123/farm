package com.farmstay.service;

import java.util.Map;

public interface SystemConfigService {

    /**
     * 获取所有系统配置（key-value map）
     */
    Map<String, String> getAll();

    /**
     * 获取公开配置（仅返回前端可见的非敏感配置项）
     */
    Map<String, String> getPublic();

    /**
     * 批量更新系统配置
     */
    void updateAll(Map<String, String> configs);
}
