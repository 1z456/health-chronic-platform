package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户（社区卫生中心医护/管理员）
 */
@Data
@TableName("admin_user")
public class AdminUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;      // 登录账号
    private String password;      // BCrypt 哈希
    private String realName;      // 真实姓名
    private String role;          // ADMIN / DOCTOR / NURSE
    private String phone;
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
