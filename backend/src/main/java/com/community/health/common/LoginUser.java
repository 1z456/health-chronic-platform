package com.community.health.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录用户上下文对象，由 JWT 拦截器解析后注入
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    private String id;
    private String username;
    private String realName;
    private String roleCode;
    private String roleName;
}
