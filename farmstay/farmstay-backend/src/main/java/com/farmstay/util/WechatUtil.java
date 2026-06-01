package com.farmstay.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.config.properties.WechatProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WechatUtil {

    private final WechatProperties wechatProperties;

    private static final String CODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid={}&secret={}&js_code={}&grant_type=authorization_code";

    /**
     * 用小程序 code 换取 openId、sessionKey、unionId
     *
     * @param code wx.login() 返回的临时 code
     * @return JSONObject 包含 openid、session_key、unionid（可选）
     * @throws BusinessException(1001) 当微信接口返回错误时
     */
    public JSONObject code2Session(String code) {
        String url = StrUtil.format(CODE2SESSION_URL,
                wechatProperties.getAppId(),
                wechatProperties.getAppSecret(),
                code);

        log.debug("请求微信 code2Session: appId={}", wechatProperties.getAppId());
        String response = HttpUtil.get(url);
        JSONObject json = JSONUtil.parseObj(response);

        if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
            log.error("微信 code2Session 失败: errcode={}, errmsg={}",
                    json.getInt("errcode"), json.getStr("errmsg"));
            throw new BusinessException(ErrorCode.WX_LOGIN_FAILED,
                    "微信登录失败: " + json.getStr("errmsg"));
        }

        log.debug("微信 code2Session 成功: openid={}", json.getStr("openid"));
        return json;
    }
}
