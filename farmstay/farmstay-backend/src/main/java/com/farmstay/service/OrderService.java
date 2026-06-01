package com.farmstay.service;

import com.farmstay.dto.PlaceOrderDTO;
import com.farmstay.vo.OrderListVO;
import com.farmstay.vo.OrderVO;

public interface OrderService {

    /**
     * 提交订单：校验菜品 → 计算金额 → 生成订单号 → 写入订单/明细/预订 → 清空购物车
     */
    OrderVO placeOrder(Long userId, PlaceOrderDTO dto);

    /**
     * 分页查询我的订单列表
     */
    java.util.List<OrderListVO> pageUserOrders(Long userId, int page, int pageSize, String status);

    /**
     * 查询订单详情（含明细、预订信息、支付记录）
     */
    OrderVO getOrderDetail(Long userId, String orderNo);

    /**
     * 用户取消订单（校验状态可取消后执行）
     */
    void cancelOrder(Long userId, String orderNo, String reason);

    /**
     * 再次下单：将订单中的菜品复制到购物车（跳过已下架菜品）
     */
    void reorder(Long userId, String orderNo);
}
