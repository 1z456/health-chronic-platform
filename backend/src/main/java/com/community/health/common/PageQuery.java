package com.community.health.common;

import lombok.Data;

/**
 * 分页查询基础参数
 */
@Data
public class PageQuery {

    private Long current = 1L;
    private Long size = 10L;

    public Long getCurrent() {
        return current == null || current < 1 ? 1L : current;
    }

    public Long getSize() {
        if (size == null || size < 1) {
            return 10L;
        }
        return size > 200 ? 200L : size;
    }
}
