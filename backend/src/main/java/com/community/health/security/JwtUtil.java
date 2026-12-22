package com.community.health.security;

import com.community.health.common.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 令牌生成与解析
 */
@Component
public class JwtUtil {

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtUtil(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发令牌，载荷中携带用户标识、姓名与角色
     */
    public String generate(LoginUser user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + properties.getExpireHours() * 3600_000L);
        return Jwts.builder()
                .subject(user.getId())
                .claim("username", user.getUsername())
                .claim("realName", user.getRealName())
                .claim("roleCode", user.getRoleCode())
                .claim("roleName", user.getRoleName())
                .issuedAt(now)
                .expiration(expire)
                .signWith(key)
                .compact();
    }

    /**
     * 解析令牌，失败（过期/签名不匹配）时抛出 JwtException
     */
    public LoginUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        LoginUser user = new LoginUser();
        user.setId(claims.getSubject());
        user.setUsername(claims.get("username", String.class));
        user.setRealName(claims.get("realName", String.class));
        user.setRoleCode(claims.get("roleCode", String.class));
        user.setRoleName(claims.get("roleName", String.class));
        return user;
    }

    public long getExpireSeconds() {
        return properties.getExpireHours() * 3600L;
    }
}
