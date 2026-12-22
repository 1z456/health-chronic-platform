package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系统用户
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private String username;
    private String password;
    private String realName;
    private String phone;
    /** 角色编码，对应 sys_role.role_code */
    private String roleCode;
    /** 1 启用 0 停用 */
    private Integer status;
    private LocalDateTime lastLoginTime;
    private String remark;
}
