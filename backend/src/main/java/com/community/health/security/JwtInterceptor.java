package com.community.health.security;

import com.community.health.common.LoginUser;
import com.community.health.common.UserContext;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * JWT 认证拦截器：校验令牌、注入用户上下文、校验角色权限
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final String ADMIN = "ADMIN";

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null || token.isBlank()) {
            writeError(response, 401, "登录状态已失效，请重新登录");
            return false;
        }

        LoginUser user;
        try {
            user = jwtUtil.parse(token);
        } catch (JwtException | IllegalArgumentException e) {
            writeError(response, 401, "登录状态已失效，请重新登录");
            return false;
        }
        UserContext.set(user);

        // 角色权限校验
        if (handler instanceof HandlerMethod handlerMethod) {
            RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
            if (requireRole == null) {
                requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
            }
            if (requireRole != null) {
                String role = user.getRoleCode();
                boolean allowed = ADMIN.equals(role) || Arrays.asList(requireRole.value()).contains(role);
                if (!allowed) {
                    writeError(response, 403, "当前角色无权执行该操作");
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        // 仅接受请求头传递令牌，避免 token 出现在 URL、日志与 Referer 中
        return null;
    }

    private void writeError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
