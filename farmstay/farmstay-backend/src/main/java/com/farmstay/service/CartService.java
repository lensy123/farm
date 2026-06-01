package com.farmstay.service;

import com.farmstay.dto.CartAddDTO;
import com.farmstay.vo.CartVO;

public interface CartService {

    /**
     * 查询购物车列表，实时关联菜品信息并计算总金额
     */
    CartVO list(Long userId, String orderType);

    /**
     * 加入购物车：同一菜品已存在则累加数量，不存在则新增
     */
    void add(Long userId, CartAddDTO dto);

    /**
     * 修改数量：quantity <= 0 时自动删除
     */
    void updateQuantity(Long userId, Long cartId, Integer quantity);

    /**
     * 删除单条购物车记录
     */
    void deleteItem(Long userId, Long cartId);

    /**
     * 清空购物车（按 user_id + order_type）
     */
    void clear(Long userId, String orderType);
}
