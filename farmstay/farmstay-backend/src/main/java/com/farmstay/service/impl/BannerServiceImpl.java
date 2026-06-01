package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.BannerSaveDTO;
import com.farmstay.entity.Banner;
import com.farmstay.mapper.BannerMapper;
import com.farmstay.service.BannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final long BANNER_CACHE_TTL = 2;

    @Override
    public List<Banner> listEnabled() {
        String cached = stringRedisTemplate.opsForValue().get(RedisKeys.BANNER_LIST);
        if (cached != null) {
            log.debug("Banner 列表命中 Redis 缓存");
            return JSONUtil.toList(cached, Banner.class);
        }

        log.debug("Banner 列表缓存未命中，查询数据库");
        List<Banner> banners = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getStatus, 1)
                        .orderByAsc(Banner::getSort)
        );

        stringRedisTemplate.opsForValue().set(
                RedisKeys.BANNER_LIST,
                JSONUtil.toJsonStr(banners),
                BANNER_CACHE_TTL,
                TimeUnit.HOURS
        );

        return banners;
    }

    @Override
    public List<Banner> listAll() {
        return bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort)
        );
    }

    @Override
    @Transactional
    public void save(BannerSaveDTO dto) {
        Banner banner = new Banner();
        BeanUtil.copyProperties(dto, banner);
        banner.setStatus(1);
        bannerMapper.insert(banner);
        evictCache();
        log.info("新增 Banner: id={}, title={}", banner.getId(), banner.getTitle());
    }

    @Override
    @Transactional
    public void update(Long id, BannerSaveDTO dto) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Banner 不存在");
        }
        BeanUtil.copyProperties(dto, banner, "id", "status", "createdAt", "updatedAt");
        bannerMapper.updateById(banner);
        evictCache();
        log.info("更新 Banner: id={}, title={}", id, banner.getTitle());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Banner 不存在");
        }
        bannerMapper.deleteById(id);
        evictCache();
        log.info("删除 Banner: id={}, title={}", id, banner.getTitle());
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Banner 不存在");
        }
        banner.setStatus(status);
        bannerMapper.updateById(banner);
        evictCache();
        log.info("切换 Banner 状态: id={}, status={}", id, status);
    }

    @Override
    @Transactional
    public void batchSort(java.util.List<com.farmstay.dto.BatchSortDTO.SortItem> items) {
        for (var item : items) {
            Banner banner = bannerMapper.selectById(item.getId());
            if (banner == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "Banner 不存在: id=" + item.getId());
            }
            banner.setSort(item.getSort());
            bannerMapper.updateById(banner);
        }
        evictCache();
        log.info("批量更新 Banner 排序: count={}", items.size());
    }

    private void evictCache() {
        stringRedisTemplate.delete(RedisKeys.BANNER_LIST);
        log.debug("已清除 Banner 缓存: {}", RedisKeys.BANNER_LIST);
    }
}
