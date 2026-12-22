package com.community.health.common;

import lombok.Getter;

/**
 * 业务异常：由业务规则主动抛出，由全局异常处理器统一转换为标准响应体
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
