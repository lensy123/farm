package com.farmstay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.CartAddDTO;
import com.farmstay.entity.Cart;
import com.farmstay.entity.Category;
import com.farmstay.entity.Dish;
import com.farmstay.mapper.CartMapper;
import com.farmstay.mapper.CategoryMapper;
import com.farmstay.mapper.DishMapper;
import com.farmstay.service.CartService;
import com.farmstay.vo.CartItemVO;
import com.farmstay.vo.CartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final DishMapper dishMapper;
    private final CategoryMapper categoryMapper;

    private static final Set<String> VALID_ORDER_TYPES = Set.of("reservation", "dine_in");

    @Override
    public CartVO list(Long userId, String orderType) {
        List<Cart> cartItems = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getOrderType, orderType)
        );

        return buildCartVO(cartItems);
    }

    @Override
    @Transactional
    public void add(Long userId, CartAddDTO dto) {
        if (!VALID_ORDER_TYPES.contains(dto.getOrderType())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "orderType 必须为 reservation 或 dine_in");
        }

        // 校验菜品存在且上架
        Dish dish = dishMapper.selectById(dto.getDishId());
        if (dish == null) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }
        if (dish.getStatus() != 1) {
            throw new BusinessException(ErrorCode.DISH_OFFLINE);
        }

        // 查找是否已有同用户+同菜品+同 orderType 的记录
        Cart existing = cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getDishId, dto.getDishId())
                        .eq(Cart::getOrderType, dto.getOrderType())
        );

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
            cartMapper.updateById(existing);
            log.debug("购物车累加: userId={}, dishId={}, newQty={}",
                    userId, dto.getDishId(), existing.getQuantity());
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setDishId(dto.getDishId());
            cart.setQuantity(dto.getQuantity());
            cart.setOrderType(dto.getOrderType());
            cartMapper.insert(cart);
            log.debug("购物车新增: userId={}, dishId={}, qty={}",
                    userId, dto.getDishId(), dto.getQuantity());
        }
    }

    @Override
    @Transactional
    public void updateQuantity(Long userId, Long cartId, Integer quantity) {
        Cart cart = getCartWithOwnerCheck(cartId, userId);

        if (quantity == null || quantity <= 0) {
            cartMapper.deleteById(cartId);
            log.debug("购物车数量<=0 自动删除: cartId={}", cartId);
        } else {
            cart.setQuantity(quantity);
            cartMapper.updateById(cart);
            log.debug("购物车修改数量: cartId={}, qty={}", cartId, quantity);
        }
    }

    @Override
    @Transactional
    public void deleteItem(Long userId, Long cartId) {
        getCartWithOwnerCheck(cartId, userId);
        cartMapper.deleteById(cartId);
        log.debug("购物车删除单条: cartId={}", cartId);
    }

    @Override
    @Transactional
    public void clear(Long userId, String orderType) {
        cartMapper.delete(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getOrderType, orderType)
        );
        log.info("购物车已清空: userId={}, orderType={}", userId, orderType);
    }

    // ========================
    // 私有方法
    // ========================

    private Cart getCartWithOwnerCheck(Long cartId, Long userId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "购物车记录不存在");
        }
        return cart;
    }

    private CartVO buildCartVO(List<Cart> cartItems) {
        CartVO vo = new CartVO();
        if (cartItems == null || cartItems.isEmpty()) {
            vo.setItems(Collections.emptyList());
            vo.setTotalAmount(0L);
            vo.setTotalCount(0);
            return vo;
        }

        // 批量查询菜品
        Set<Long> dishIds = cartItems.stream()
                .map(Cart::getDishId)
                .collect(Collectors.toSet());
        Map<Long, Dish> dishMap = dishMapper.selectBatchIds(dishIds).stream()
                .collect(Collectors.toMap(Dish::getId, Function.identity()));

        // 批量查询分类
        Set<Long> categoryIds = dishMap.values().stream()
                .map(Dish::getCategoryId)
                .collect(Collectors.toSet());
        Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        // 组装 CartItemVO
        long totalAmount = 0L;
        int totalCount = 0;
        List<CartItemVO> itemVOs = new ArrayList<>();

        for (Cart cart : cartItems) {
            Dish dish = dishMap.get(cart.getDishId());
            if (dish == null) {
                continue;
            }
            Category category = categoryMap.get(dish.getCategoryId());

            CartItemVO item = new CartItemVO();
            item.setId(cart.getId());
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());
            item.setDishImage(dish.getImage());
            item.setDishPrice(dish.getPrice());
            item.setCategoryName(category != null ? category.getName() : null);
            item.setQuantity(cart.getQuantity());
            item.setSubtotal(dish.getPrice() * cart.getQuantity());

            totalAmount += item.getSubtotal();
            totalCount += cart.getQuantity();
            itemVOs.add(item);
        }

        vo.setItems(itemVOs);
        vo.setTotalAmount(totalAmount);
        vo.setTotalCount(totalCount);
        return vo;
    }
}
