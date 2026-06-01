package com.farmstay.service;

import com.farmstay.vo.ReservationVO;

import java.util.List;
import java.util.Map;

public interface AdminReservationService {

    /**
     * 分页查询预订列表（管理端），支持按日期/状态筛选
     */
    List<ReservationVO> pageReservations(int page, int pageSize, String date, String status);

    /**
     * 确认到店：将订单状态从 RESERVED 变更为 ARRIVED
     */
    void confirmArrive(String orderNo);

    /**
     * 取消预订：将订单状态变更为 CANCELLED
     */
    void cancelReservation(String orderNo, String reason);

    /**
     * 按月份查询预订日历：返回该月每天预订数量
     */
    Map<String, Integer> getCalendar(int year, int month);
}
