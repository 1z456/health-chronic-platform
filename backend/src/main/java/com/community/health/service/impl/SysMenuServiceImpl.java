package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.entity.SysMenu;
import com.community.health.mapper.SysMenuMapper;
import com.community.health.service.SysMenuService;
import com.community.health.vo.MenuVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单服务
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<MenuVO> tree() {
        List<SysMenu> menus = list(new LambdaQueryWrapper<SysMenu>()
                .in(SysMenu::getMenuType, 0, 1)
                .orderByAsc(SysMenu::getSort));
        Map<String, MenuVO> map = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            MenuVO vo = new MenuVO();
            vo.setId(menu.getId());
            vo.setParentId(menu.getParentId());
            vo.setMenuName(menu.getMenuName());
            vo.setPath(menu.getPath());
            vo.setIcon(menu.getIcon());
            vo.setSort(menu.getSort());
            vo.setMenuType(menu.getMenuType());
            map.put(menu.getId(), vo);
        }
        List<MenuVO> roots = new ArrayList<>();
        for (MenuVO vo : map.values()) {
            MenuVO parent = vo.getParentId() == null ? null : map.get(vo.getParentId());
            if (parent == null) {
                roots.add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }
}
