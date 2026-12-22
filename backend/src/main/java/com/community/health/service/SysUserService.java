package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.UserQuery;
import com.community.health.entity.SysUser;
import com.community.health.vo.UserVO;

public interface SysUserService extends IService<SysUser> {

    IPage<UserVO> pageQuery(UserQuery query);

    String createUser(SysUser user);

    void updateUser(SysUser user);

    void resetPassword(String id, String newPassword);

    void deleteUser(String id);

    void changeStatus(String id, Integer status);
}
