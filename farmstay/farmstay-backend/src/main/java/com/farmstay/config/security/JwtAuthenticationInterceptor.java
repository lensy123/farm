package com.farmstay.config.security;

import com.farmstay.common.annotation.SkipAuth;
import com.farmstay.common.context.UserContext;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        // @SkipAuth 注解标记的方法跳过认证
        if (handler instanceof HandlerMethod hm
                && hm.getMethodAnnotation(SkipAuth.class) != null) {
            return true;
        }

        String path = request.getRequestURI();
        String token = extractToken(request);

        if (!StringUtils.hasText(token)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少认证 Token");
        }

        Claims claims = jwtUtil.parseToken(token);
        Long userId = claims.get("userId", Long.class);
        String role = claims.get("role", String.class);

        if (userId == null || !StringUtils.hasText(role)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        // /api/admin/** 要求 ADMIN 角色
        if (path.startsWith("/api/admin/") && !JwtUtil.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "需要管理员权限");
        }

        UserContext.setUserId(userId);
        UserContext.setRole(role);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (StringUtils.hasText(header) && header.startsWith(PREFIX)) {
            return header.substring(PREFIX.length());
        }
        return null;
    }
}
