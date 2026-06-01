package com.farmstay.service;

import com.farmstay.dto.UserProfileUpdateRequest;
import com.farmstay.dto.WxLoginRequest;
import com.farmstay.vo.LoginVO;
import com.farmstay.vo.UserVO;

public interface UserService {

    /**
     * 微信登录：code 换 openId → 查找或创建用户 → 生成 JWT
     */
    LoginVO wxLogin(WxLoginRequest request);

    /**
     * 获取当前用户信息
     */
    UserVO getProfile(Long userId);

    /**
     * 更新用户信息（昵称、头像）
     */
    void updateProfile(Long userId, UserProfileUpdateRequest request);
}
