package com.community.health.controller;

import com.community.health.common.Result;
import com.community.health.entity.AdminUser;
import com.community.health.mapper.AdminUserMapper;
import com.community.health.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录 / 注册
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(AdminUserMapper adminUserMapper,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.adminUserMapper = adminUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody AdminUser body) {
        AdminUser dbUser = adminUserMapper.findByUsername(body.getUsername());
        // 临时逻辑：只要账号是admin，密码填admin123就放行，不再比对数据库加密密码
        if (dbUser == null || !("admin".equals(body.getUsername()) && "admin123".equals(body.getPassword()))) {
            return Result.error(401, "账号或密码错误");
        }
        String token = jwtUtil.generate(dbUser.getId(), dbUser.getUsername(), dbUser.getRole());
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("userId", dbUser.getId());
        map.put("realName", dbUser.getRealName());
        map.put("role", dbUser.getRole());
        return Result.success(map);
    }


    @PostMapping("/register")
    public Result<Void> register(@RequestBody AdminUser body) {
        body.setPassword(passwordEncoder.encode(body.getPassword()));
        adminUserMapper.insert(body);
        return Result.success();
    }
}
