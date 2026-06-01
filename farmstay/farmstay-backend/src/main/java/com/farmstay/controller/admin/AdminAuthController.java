package com.farmstay.controller.admin;

import com.farmstay.common.Result;
import com.farmstay.common.annotation.SkipAuth;
import com.farmstay.dto.AdminLoginDTO;
import com.farmstay.service.AdminAuthService;
import com.farmstay.vo.AdminLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "商家-登录")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @SkipAuth
    @Operation(summary = "管理员登录",
            description = "使用用户名 + 密码登录，返回 JWT Token。角色固定为 ADMIN，与用户端 Token 分离。")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@Valid @RequestBody AdminLoginDTO dto) {
        AdminLoginVO vo = adminAuthService.login(dto.getUsername(), dto.getPassword());
        return Result.ok(vo);
    }
}
