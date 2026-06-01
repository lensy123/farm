package com.farmstay.service;

import com.farmstay.vo.*;

import java.util.List;

public interface StatService {

    /**
     * 经营概览：今日/本周/本月的营业额和订单数
     */
    StatOverviewVO getOverview();

    /**
     * 营业额趋势：折线图数据（日期 + 金额），日期缺口已补 0
     */
    StatTrendVO getTrend(String type);

    /**
     * 热门菜品 TOP10
     */
    List<HotDishVO> getHotDishes(int days);

    /**
     * 订单状态分布
     */
    List<OrderStatusStatVO> getOrderStatusDistribution();

    /**
     * 导出营业数据（Excel），返回导出 VO 列表
     */
    List<StatExportVO> exportStat(String startDate, String endDate);
}
