package com.farmstay.mapper;

import com.farmstay.vo.HotDishVO;
import com.farmstay.vo.OrderStatusStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface StatMapper {

    /**
     * 查询经营概览：今日/本周/本月的营业额和订单数
     */
    Map<String, Object> selectOverview();

    /**
     * 查询营业额趋势：按日期分组的日/月营业额
     *
     * @param type   week | month | year
     * @param limit  数据条数（7/30/12）
     * @param format MySQL DATE_FORMAT 格式字符串
     */
    List<Map<String, Object>> selectTrend(@Param("type") String type,
                                          @Param("limit") int limit,
                                          @Param("format") String format);

    /**
     * 热门菜品 TOP10
     */
    List<HotDishVO> selectHotDishes(@Param("days") int days);

    /**
     * 订单状态分布统计
     */
    List<OrderStatusStatVO> selectOrderStatusDistribution();

    /**
     * 导出营业数据：按日期统计订单数、营业额、预订数、到店数
     */
    List<Map<String, Object>> selectExportStat(@Param("startDate") String startDate,
                                               @Param("endDate") String endDate);
}
