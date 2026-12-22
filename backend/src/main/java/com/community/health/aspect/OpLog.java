package com.community.health.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在控制器方法上，由切面自动记录
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OpLog {
    /** 业务模块名称 */
    String module();

    /** 操作类型：新增、修改、删除、导入、处置、导出等 */
    String type();
}
