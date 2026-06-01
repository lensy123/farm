package com.farmstay.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.UserProfileUpdateRequest;
import com.farmstay.dto.WxLoginRequest;
import com.farmstay.entity.User;
import com.farmstay.mapper.UserMapper;
import com.farmstay.service.UserService;
import com.farmstay.util.JwtUtil;
import com.farmstay.util.WechatUtil;
import com.farmstay.vo.LoginVO;
import com.farmstay.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final WechatUtil wechatUtil;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public LoginVO wxLogin(WxLoginRequest request) {
        // 1. code 换 openId
        JSONObject wxResult = wechatUtil.code2Session(request.getCode());
        String openid = wxResult.getStr("openid");
        String unionid = wxResult.getStr("unionid");

        // 2. 查找或创建用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, openid)
        );

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setUnionid(unionid);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("新用户注册: id={}, openid={}", user.getId(), openid);
        } else {
            // 更新 unionid（可能首次获取不到）
            if (unionid != null && !unionid.equals(user.getUnionid())) {
                user.setUnionid(unionid);
                userMapper.updateById(user);
            }
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "账号已被禁用，请联系商家");
        }

        // 4. 生成 JWT
        String token = jwtUtil.generateToken(user.getId(), JwtUtil.ROLE_USER);

        // 5. 构建响应
        UserVO userVO = UserVO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .build();

        return LoginVO.builder()
                .token(token)
                .userInfo(userVO)
                .build();
    }

    @Override
    public UserVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在");
        }
        return UserVO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .build();
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, UserProfileUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在");
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        userMapper.updateById(user);
        log.info("更新用户信息: id={}", userId);
    }
}
