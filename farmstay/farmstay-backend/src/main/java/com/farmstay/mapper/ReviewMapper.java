package com.farmstay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.entity.Review;
import com.farmstay.vo.ReviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /** 分页查询用户评价列表（关联 dish、user） */
    Page<ReviewVO> selectUserReviews(Page<ReviewVO> page, @Param("userId") Long userId);

    /** 分页查询某菜品的评价列表 */
    Page<ReviewVO> selectDishReviews(Page<ReviewVO> page, @Param("dishId") Long dishId);

    /** 分页查询所有评价（管理端，可选 dishId 和 status 筛选） */
    Page<ReviewVO> selectAdminReviews(Page<ReviewVO> page,
                                      @Param("dishId") Long dishId,
                                      @Param("status") Integer status);

    /** 菜品评分统计：按 dish_id 分组，返回原始聚合数据，Java 层组装为 VO */
    List<Map<String, Object>> selectDishRatings();
}
