package com.farmstay.common.constants;

public class RedisKeys {

    private RedisKeys() {}

    /** 菜单分类 + 菜品数据 */
    public static final String MENU_CATEGORIES = "farmstay:menu:categories";

    /** 某分类下的菜品列表，后缀 :{categoryId} */
    public static final String MENU_DISHES_PREFIX = "farmstay:menu:dishes:";

    /** 首页 Banner 列表 */
    public static final String BANNER_LIST = "farmstay:banner:list";

    /** 热门菜品排行 */
    public static final String HOT_DISHES = "farmstay:hot:dishes";

    /** 用户 Token 缓存，后缀 :{userId} */
    public static final String USER_TOKEN_PREFIX = "farmstay:user:token:";

    /** 管理员 Token 缓存，后缀 :{userId} */
    public static final String ADMIN_TOKEN_PREFIX = "farmstay:admin:token:";

    /** 每日订单序号，后缀 :{yyyyMMdd} */
    public static final String ORDER_SEQ_PREFIX = "farmstay:order:seq:";

    /** 系统配置缓存 */
    public static final String SYSTEM_CONFIG = "farmstay:system:config";

    /** 经营概览统计缓存 */
    public static final String STAT_OVERVIEW = "farmstay:stat:overview";

    /** 热门菜品统计缓存，后缀 :{days} */
    public static final String STAT_HOT_DISHES_PREFIX = "farmstay:stat:hot:";

    /** 微信小程序 access_token 缓存 */
    public static final String WX_ACCESS_TOKEN = "farmstay:wx:access_token";

    /** 菜品评分统计缓存，后缀 :{dishId} */
    public static final String REVIEW_RATING_PREFIX = "farmstay:review:rating:";
}
