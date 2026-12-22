package com.community.health.controller;

import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.LoginRequest;
import com.community.health.dto.PasswordRequest;
import com.community.health.service.AuthService;
import com.community.health.vo.LoginVO;
import com.community.health.vo.MenuVO;
import com.community.health.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 认证与权限（F1）
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok("登录成功", authService.login(request));
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.currentUser());
    }

    @GetMapping("/menus")
    public Result<List<MenuVO>> menus() {
        return Result.ok(authService.menus(authService.currentUser().getRoleCode()));
    }

    @PutMapping("/password")
    @OpLog(module = "认证与权限", type = "修改密码")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest request) {
        authService.changePassword(request);
        return Result.ok("密码修改成功", null);
    }

    @PostMapping("/logout")
    @OpLog(module = "认证与权限", type = "登出")
    public Result<Void> logout() {
        return Result.ok("已退出登录", null);
    }
}
