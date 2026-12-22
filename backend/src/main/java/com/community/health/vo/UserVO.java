package com.community.health.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private String id;
    private String username;
    private String realName;
    private String phone;
    private String roleCode;
    private String roleName;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private String remark;
}
