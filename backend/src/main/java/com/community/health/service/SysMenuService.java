package com.community.health.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.SysMenu;
import com.community.health.vo.MenuVO;

import java.util.List;

public interface SysMenuService extends IService<SysMenu> {

    /** 全部目录与菜单的树形结构，用于角色授权 */
    List<MenuVO> tree();
}
