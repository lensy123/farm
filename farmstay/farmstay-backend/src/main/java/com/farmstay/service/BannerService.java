package com.farmstay.service;

import com.farmstay.dto.BannerSaveDTO;
import com.farmstay.entity.Banner;

import java.util.List;

public interface BannerService {

    /**
     * 获取启用的 Banner 列表（用户端，优先 Redis 缓存）
     */
    List<Banner> listEnabled();

    /**
     * 获取全部 Banner 列表（管理端，按 sort 排序）
     */
    List<Banner> listAll();

    /**
     * 新增 Banner，清除缓存
     */
    void save(BannerSaveDTO dto);

    /**
     * 更新 Banner，清除缓存
     */
    void update(Long id, BannerSaveDTO dto);

    /**
     * 删除 Banner，清除缓存
     */
    void delete(Long id);

    /**
     * 切换 Banner 启用/禁用状态，清除缓存
     */
    void updateStatus(Long id, Integer status);

    /**
     * 批量更新排序值，清除缓存
     */
    void batchSort(java.util.List<com.farmstay.dto.BatchSortDTO.SortItem> items);
}
