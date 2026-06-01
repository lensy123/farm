package com.farmstay.service;

import com.farmstay.dto.OrderStatusActionDTO;
import com.farmstay.vo.OrderListVO;
import com.farmstay.vo.OrderVO;

import java.util.List;

public interface AdminOrderService {

    /**
     * 分页查询订单（管理端），支持按状态/类型/日期/关键词筛选
     */
    List<OrderListVO> pageOrders(int page, int pageSize, String status, String orderType,
                                  String startDate, String endDate, String keyword);

    /**
     * 查询订单详情（含用户信息、明细、预订、支付记录）
     */
    OrderVO getOrderDetail(String orderNo);

    /**
     * 执行订单状态操作（接单/出餐/完成/结账/到店/取消）
     */
    void performAction(String orderNo, OrderStatusActionDTO dto);
}
