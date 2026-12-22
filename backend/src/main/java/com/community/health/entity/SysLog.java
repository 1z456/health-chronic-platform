package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_log")
public class SysLog extends BaseEntity {

    private String userId;
    private String username;
    /** 业务模块 */
    private String module;
    /** 操作类型：登录、新增、修改、删除、查询、导入、处置 */
    private String operationType;
    private String content;
    private String requestUrl;
    private String requestMethod;
    private String ip;
    private Long costTime;
    /** 1 成功 0 失败 */
    private Integer status;
}
