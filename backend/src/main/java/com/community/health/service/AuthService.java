package com.community.health.service;

import com.community.health.dto.LoginRequest;
import com.community.health.dto.PasswordRequest;
import com.community.health.vo.LoginVO;
import com.community.health.vo.MenuVO;
import com.community.health.vo.UserVO;

import java.util.List;

public interface AuthService {

    LoginVO login(LoginRequest request);

    UserVO currentUser();

    List<MenuVO> menus(String roleCode);

    void changePassword(PasswordRequest request);
}
