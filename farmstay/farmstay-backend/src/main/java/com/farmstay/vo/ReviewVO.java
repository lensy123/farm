package com.farmstay.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "评价信息")
public class ReviewVO {

    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "菜品ID")
    private Long dishId;

    @Schema(description = "菜品名称")
    private String dishName;

    @Schema(description = "菜品图片")
    private String dishImage;

    @Schema(description = "评分：1~5")
    private Integer rating;

    @Schema(description = "评价内容")
    private String content;

    /** MyBatis 映射用：DB 中 JSON 字符串，不序列化到响应 */
    @JsonIgnore
    private String imagesJson;

    /** API 响应用：图片 URL 列表，由 Service 层从 imagesJson 转换 */
    @JsonProperty("images")
    @Schema(description = "评价图片URL列表")
    private List<String> images;

    @Schema(description = "状态：1=显示，0=隐藏")
    private Integer status;

    @Schema(description = "创建时间")
    private String createdAt;
}
