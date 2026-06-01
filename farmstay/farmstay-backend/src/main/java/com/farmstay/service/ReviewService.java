package com.farmstay.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.dto.ReviewDTO;
import com.farmstay.vo.DishRatingVO;
import com.farmstay.vo.ReviewVO;

import java.util.List;

public interface ReviewService {

    /** 用户提交评价（批量） */
    void submit(Long userId, ReviewDTO dto);

    /** 用户分页查询自己的评价 */
    Page<ReviewVO> pageUserReviews(Long userId, int page, int pageSize);

    /** 分页查询某菜品的评价 */
    Page<ReviewVO> pageDishReviews(Long dishId, int page, int pageSize);

    /** 管理端分页查询评价 */
    Page<ReviewVO> pageAdminReviews(int page, int pageSize, Long dishId, Integer status);

    /** 管理端切换评价显示/隐藏 */
    void updateStatus(Long id, Integer status);

    /** 管理端删除评价（软删除，status=0） */
    void delete(Long id);

    /** 管理端查询菜品评分统计 */
    List<DishRatingVO> getDishRatings();
}
