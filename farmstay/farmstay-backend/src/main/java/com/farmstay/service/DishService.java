package com.farmstay.service;

import com.farmstay.dto.DishSaveDTO;
import com.farmstay.vo.DishDetailVO;
import com.farmstay.vo.DishVO;

import java.util.List;

public interface DishService {

    /**
     * 分页查询指定分类下的菜品（管理端，含下架）
     */
    List<DishVO> listByCategory(Long categoryId, int page, int pageSize);

    /**
     * 获取菜品详情（用户端，含评价摘要）
     */
    DishDetailVO getDetail(Long id);

    /**
     * 新增菜品，清除对应分类缓存
     */
    void save(DishSaveDTO dto);

    /**
     * 更新菜品，清除对应分类缓存
     */
    void update(Long id, DishSaveDTO dto);

    /**
     * 删除菜品
     */
    void delete(Long id);

    /**
     * 切换菜品上下架状态，清除对应分类缓存
     */
    void updateStatus(Long id, Integer status);

    /**
     * 切换招牌推荐状态，清除对应分类缓存
     */
    void toggleRecommended(Long id);

    /**
     * 批量上下架菜品，清除对应分类缓存
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
