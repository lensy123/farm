package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.CategorySaveRequest;
import com.farmstay.entity.Category;
import com.farmstay.entity.Dish;
import com.farmstay.mapper.CategoryMapper;
import com.farmstay.mapper.DishMapper;
import com.farmstay.service.CategoryService;
import com.farmstay.vo.CategoryVO;
import com.farmstay.vo.DishVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final DishMapper dishMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final long MENU_CACHE_TTL = 1; // 小时

    // ========================
    // 用户端：带菜品的分类列表（Redis 缓存）
    // ========================

    @Override
    public List<CategoryVO> listEnabledWithDishes() {
        // 1. 尝试读缓存
        String cached = stringRedisTemplate.opsForValue().get(RedisKeys.MENU_CATEGORIES);
        if (cached != null) {
            log.debug("菜单分类命中 Redis 缓存");
            return JSONUtil.toList(cached, CategoryVO.class);
        }

        // 2. 缓存未命中，查询数据库
        log.debug("菜单分类缓存未命中，查询数据库");
        List<CategoryVO> list = buildMenuFromDb();

        // 3. 写入缓存
        stringRedisTemplate.opsForValue().set(
                RedisKeys.MENU_CATEGORIES,
                JSONUtil.toJsonStr(list),
                MENU_CACHE_TTL,
                TimeUnit.HOURS
        );

        return list;
    }

    private List<CategoryVO> buildMenuFromDb() {
        // 查询所有启用分类，按 sort 升序
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getStatus, 1)
                        .orderByAsc(Category::getSort)
        );

        List<CategoryVO> result = new ArrayList<>();
        for (Category cat : categories) {
            CategoryVO vo = new CategoryVO();
            vo.setId(cat.getId());
            vo.setName(cat.getName());
            vo.setIcon(cat.getIcon());
            vo.setSort(cat.getSort());

            // 查询该分类下所有上架菜品
            List<Dish> dishes = dishMapper.selectList(
                    new LambdaQueryWrapper<Dish>()
                            .eq(Dish::getCategoryId, cat.getId())
                            .eq(Dish::getStatus, 1)
                            .orderByAsc(Dish::getSort)
            );

            List<DishVO> dishVOs = dishes.stream()
                    .map(d -> {
                        DishVO dv = new DishVO();
                        dv.setId(d.getId());
                        dv.setCategoryId(d.getCategoryId());
                        dv.setName(d.getName());
                        dv.setImage(d.getImage());
                        dv.setPrice(d.getPrice());
                        dv.setOriginalPrice(d.getOriginalPrice());
                        dv.setUnit(d.getUnit());
                        dv.setDescription(d.getDescription());
                        dv.setIsRecommended(d.getIsRecommended());
                        dv.setSort(d.getSort());
                        return dv;
                    })
                    .toList();

            vo.setDishes(dishVOs);
            result.add(vo);
        }
        return result;
    }

    // ========================
    // 管理端：分类 CRUD
    // ========================

    @Override
    public List<CategoryVO> listAdmin() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
        );

        List<CategoryVO> result = new ArrayList<>();
        for (Category cat : categories) {
            CategoryVO vo = new CategoryVO();
            BeanUtil.copyProperties(cat, vo);

            // 统计该分类下的菜品数量（含下架的）
            Long count = dishMapper.selectCount(
                    new LambdaQueryWrapper<Dish>()
                            .eq(Dish::getCategoryId, cat.getId())
            );
            vo.setDishCount(count.intValue());
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional
    public void save(CategorySaveRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setSort(request.getSort() != null ? request.getSort() : 0);
        category.setStatus(1);
        categoryMapper.insert(category);
        evictMenuCache();
        log.info("新增分类: id={}, name={}", category.getId(), category.getName());
    }

    @Override
    @Transactional
    public void update(Long id, CategorySaveRequest request) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        if (request.getSort() != null) {
            category.setSort(request.getSort());
        }
        categoryMapper.updateById(category);
        evictMenuCache();
        log.info("更新分类: id={}, name={}", id, request.getName());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        // 检查分类下是否存在菜品
        Long count = dishMapper.selectCount(
                new LambdaQueryWrapper<Dish>().eq(Dish::getCategoryId, id)
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_HAS_DISHES);
        }
        categoryMapper.deleteById(id);
        evictMenuCache();
        log.info("删除分类: id={}, name={}", id, category.getName());
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        category.setStatus(status);
        categoryMapper.updateById(category);
        evictMenuCache();
        log.info("切换分类状态: id={}, status={}", id, status);
    }

    @Override
    @Transactional
    public void batchSort(java.util.List<com.farmstay.dto.BatchSortDTO.SortItem> items) {
        for (var item : items) {
            Category category = categoryMapper.selectById(item.getId());
            if (category == null) {
                throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND, "分类不存在: id=" + item.getId());
            }
            category.setSort(item.getSort());
            categoryMapper.updateById(category);
        }
        evictMenuCache();
        log.info("批量更新分类排序: count={}", items.size());
    }

    // ========================
    // 缓存清除
    // ========================

    private void evictMenuCache() {
        stringRedisTemplate.delete(RedisKeys.MENU_CATEGORIES);
        log.debug("已清除菜单分类缓存: {}", RedisKeys.MENU_CATEGORIES);
    }
}
