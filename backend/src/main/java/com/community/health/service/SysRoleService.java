package com.community.health.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    List<SysRole> listAll();

    String createRole(SysRole role);

    void updateRole(SysRole role);

    void deleteRole(String id);

    List<String> menuIds(String roleId);

    void assignMenus(String roleId, List<String> menuIds);
}
