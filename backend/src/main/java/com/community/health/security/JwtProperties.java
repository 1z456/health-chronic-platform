package com.community.health.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置项
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /** 签名密钥，长度不少于 32 字节 */
    private String secret;
    /** 令牌有效期（小时） */
    private Integer expireHours = 8;
}
