package com.community.health.vo;

import lombok.Data;

import java.util.List;

@Data
public class LoginVO {
    private String token;
    private Long expiresIn;
    private UserVO user;
    private List<MenuVO> menus;
}
