package com.farmstay.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.config.properties.WechatProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class WechatAccessTokenUtil {

    private final WechatProperties wechatProperties;
    private final StringRedisTemplate stringRedisTemplate;

    /** 缓存 TTL：7000 秒，比微信官方 7200 秒略短，提前刷新 */
    private static final long ACCESS_TOKEN_TTL = 7000;

    private static final String TOKEN_URL =
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid={}&secret={}";

    /**
     * 获取微信小程序 access_token，优先从 Redis 读取，缓存 7000 秒。
     */
    public String getAccessToken() {
        String cached = stringRedisTemplate.opsForValue().get(RedisKeys.WX_ACCESS_TOKEN);
        if (cached != null) {
            log.debug("access_token 命中 Redis 缓存");
            return cached;
        }

        String url = cn.hutool.core.util.StrUtil.format(TOKEN_URL,
                wechatProperties.getAppId(),
                wechatProperties.getAppSecret());

        log.debug("请求微信 access_token");
        String response = HttpUtil.get(url);
        JSONObject json = JSONUtil.parseObj(response);

        if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
            log.error("获取 access_token 失败: errcode={}, errmsg={}",
                    json.getInt("errcode"), json.getStr("errmsg"));
            throw new BusinessException(ErrorCode.WX_LOGIN_FAILED,
                    "获取微信 access_token 失败: " + json.getStr("errmsg"));
        }

        String accessToken = json.getStr("access_token");
        int expiresIn = json.getInt("expires_in", 7200);

        stringRedisTemplate.opsForValue().set(
                RedisKeys.WX_ACCESS_TOKEN,
                accessToken,
                Math.min(ACCESS_TOKEN_TTL, expiresIn),
                TimeUnit.SECONDS
        );

        log.info("微信 access_token 已刷新: expires_in={}s", expiresIn);
        return accessToken;
    }
}
