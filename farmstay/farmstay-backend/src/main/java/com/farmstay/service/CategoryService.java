package com.farmstay.service;

import com.farmstay.dto.CategorySaveRequest;
import com.farmstay.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    /**
     * 获取启用的分类及菜品列表（用户端），优先读 Redis 缓存
     */
    List<CategoryVO> listEnabledWithDishes();

    /**
     * 获取所有分类及菜品数量（管理端）
     */
    List<CategoryVO> listAdmin();

    /**
     * 新增分类，保存后清除菜单缓存
     */
    void save(CategorySaveRequest request);

    /**
     * 更新分类，保存后清除菜单缓存
     */
    void update(Long id, CategorySaveRequest request);

    /**
     * 删除分类（分类下有菜品时不允许删除），删除后清除菜单缓存
     */
    void delete(Long id);

    /**
     * 切换分类启用/禁用状态，清除菜单缓存
     */
    void updateStatus(Long id, Integer status);

    /**
     * 批量更新排序值，清除菜单缓存
     */
    void batchSort(java.util.List<com.farmstay.dto.BatchSortDTO.SortItem> items);
}
