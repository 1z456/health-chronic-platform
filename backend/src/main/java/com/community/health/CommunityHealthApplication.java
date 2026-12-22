package com.community.health;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 居民健康管理与慢病干预平台 启动类
 */
@SpringBootApplication
@MapperScan("com.community.health.mapper")
public class CommunityHealthApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommunityHealthApplication.class, args);
    }
}
