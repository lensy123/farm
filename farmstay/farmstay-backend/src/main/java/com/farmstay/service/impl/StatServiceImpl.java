package com.farmstay.service.impl;

import cn.hutool.json.JSONUtil;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.mapper.StatMapper;
import com.farmstay.service.StatService;
import com.farmstay.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatServiceImpl implements StatService {

    private final StatMapper statMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private static final long OVERVIEW_CACHE_TTL = 5;
    private static final long HOT_DISHES_CACHE_TTL = 30;

    // ========================
    // 经营概览
    // ========================

    @Override
    public StatOverviewVO getOverview() {
        String cached = stringRedisTemplate.opsForValue().get(RedisKeys.STAT_OVERVIEW);
        if (cached != null) {
            log.debug("经营概览命中 Redis 缓存");
            return JSONUtil.toBean(cached, StatOverviewVO.class);
        }

        Map<String, Object> row = statMapper.selectOverview();
        StatOverviewVO vo = mapToOverview(row);

        stringRedisTemplate.opsForValue().set(
                RedisKeys.STAT_OVERVIEW,
                JSONUtil.toJsonStr(vo),
                OVERVIEW_CACHE_TTL,
                TimeUnit.MINUTES
        );

        return vo;
    }

    private StatOverviewVO mapToOverview(Map<String, Object> row) {
        StatOverviewVO vo = new StatOverviewVO();
        if (row == null) return vo;

        vo.setTodayRevenue(toLong(row.get("todayRevenue")));
        vo.setTodayOrderCount(toInt(row.get("todayOrderCount")));
        vo.setWeekRevenue(toLong(row.get("weekRevenue")));
        vo.setWeekOrderCount(toInt(row.get("weekOrderCount")));
        vo.setMonthRevenue(toLong(row.get("monthRevenue")));
        vo.setMonthOrderCount(toInt(row.get("monthOrderCount")));
        return vo;
    }

    // ========================
    // 营业额趋势
    // ========================

    @Override
    public StatTrendVO getTrend(String type) {
        LocalDate today = LocalDate.now();
        int limit;
        List<String> allDates;
        String dateFormat;

        switch (type) {
            case "week" -> {
                limit = 7;
                dateFormat = "%Y-%m-%d";
                allDates = new ArrayList<>();
                for (int i = limit - 1; i >= 0; i--) {
                    allDates.add(today.minusDays(i).format(DAY_FMT));
                }
            }
            case "year" -> {
                limit = 12;
                dateFormat = "%Y-%m";
                allDates = new ArrayList<>();
                YearMonth ym = YearMonth.from(today).minusMonths(limit - 1);
                for (int i = 0; i < limit; i++) {
                    allDates.add(ym.plusMonths(i).format(MONTH_FMT));
                }
            }
            default -> { // month — 30 days
                limit = 30;
                dateFormat = "%Y-%m-%d";
                allDates = new ArrayList<>();
                for (int i = limit - 1; i >= 0; i--) {
                    allDates.add(today.minusDays(i).format(DAY_FMT));
                }
            }
        }

        List<Map<String, Object>> rows = statMapper.selectTrend(type, limit, dateFormat);

        // 构建查询结果映射：date -> amount
        Map<String, Long> amountMap = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String date = String.valueOf(row.get("date"));
            amountMap.put(date, toLong(row.get("amount")));
        }

        // 日期补全：遍历完整日期列表，无数据的填充 0
        List<String> dates = new ArrayList<>();
        List<Long> amounts = new ArrayList<>();
        for (String date : allDates) {
            dates.add(date);
            amounts.add(amountMap.getOrDefault(date, 0L));
        }

        StatTrendVO vo = new StatTrendVO();
        vo.setDates(dates);
        vo.setAmounts(amounts);
        return vo;
    }

    // ========================
    // 热门菜品 TOP10
    // ========================

    @Override
    public List<HotDishVO> getHotDishes(int days) {
        String cacheKey = RedisKeys.STAT_HOT_DISHES_PREFIX + days;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("热门菜品命中 Redis 缓存: days={}", days);
            return JSONUtil.toList(cached, HotDishVO.class);
        }

        List<HotDishVO> list = statMapper.selectHotDishes(days);

        stringRedisTemplate.opsForValue().set(
                cacheKey,
                JSONUtil.toJsonStr(list),
                HOT_DISHES_CACHE_TTL,
                TimeUnit.MINUTES
        );

        return list;
    }

    // ========================
    // 订单状态分布
    // ========================

    @Override
    public List<OrderStatusStatVO> getOrderStatusDistribution() {
        return statMapper.selectOrderStatusDistribution();
    }

    // ========================
    // 导出营业数据
    // ========================

    @Override
    public List<StatExportVO> exportStat(String startDate, String endDate) {
        List<Map<String, Object>> rows = statMapper.selectExportStat(startDate, endDate);

        List<StatExportVO> list = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            StatExportVO vo = new StatExportVO();
            vo.setDate(String.valueOf(row.get("date")));
            vo.setOrderCount(toInt(row.get("orderCount")));

            long revenueFen = toLong(row.get("revenue"));
            vo.setRevenue(BigDecimal.valueOf(revenueFen)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));

            vo.setReservationCount(toInt(row.get("reservationCount")));
            vo.setDineInCount(toInt(row.get("dineInCount")));
            list.add(vo);
        }

        return list;
    }

    // ========================
    // 辅助方法
    // ========================

    private Long toLong(Object val) {
        if (val == null) return 0L;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private Integer toInt(Object val) {
        if (val == null) return 0;
        if (val instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
