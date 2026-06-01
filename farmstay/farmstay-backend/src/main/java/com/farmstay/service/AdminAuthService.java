package com.farmstay.service;

import com.farmstay.vo.AdminLoginVO;

public interface AdminAuthService {

    /**
     * 管理员登录：校验用户名密码，返回 JWT Token
     */
    AdminLoginVO login(String username, String password);
}
