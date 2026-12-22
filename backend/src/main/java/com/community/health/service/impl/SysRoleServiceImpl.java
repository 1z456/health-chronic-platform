package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.entity.SysMenu;
import com.community.health.entity.SysRole;
import com.community.health.entity.SysRoleMenu;
import com.community.health.entity.SysUser;
import com.community.health.mapper.SysMenuMapper;
import com.community.health.mapper.SysRoleMapper;
import com.community.health.mapper.SysRoleMenuMapper;
import com.community.health.mapper.SysUserMapper;
import com.community.health.service.SysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 角色与菜单授权服务
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMenuMapper roleMenuMapper;
    private final SysMenuMapper menuMapper;
    private final SysUserMapper userMapper;

    public SysRoleServiceImpl(SysRoleMenuMapper roleMenuMapper, SysMenuMapper menuMapper, SysUserMapper userMapper) {
        this.roleMenuMapper = roleMenuMapper;
        this.menuMapper = menuMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<SysRole> listAll() {
        return list(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createRole(SysRole role) {
        role.setId(null);
        if (!StringUtils.hasText(role.getRoleCode())) {
            throw new BusinessException("角色编码不能为空");
        }
        long exists = count(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, role.getRoleCode()));
        if (exists > 0) {
            throw new BusinessException("角色编码已存在");
        }
        save(role);
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role) {
        SysRole origin = role.getId() == null ? null : getById(role.getId());
        if (origin == null) {
            throw new BusinessException("角色不存在");
        }
        if (StringUtils.hasText(role.getRoleCode()) && !role.getRoleCode().equals(origin.getRoleCode())) {
            if (List.of("ADMIN", "DOCTOR", "MANAGER", "STATISTIC").contains(origin.getRoleCode())) {
                throw new BusinessException("系统内置角色不允许修改角色编码");
            }
            long users = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getRoleCode, origin.getRoleCode()));
            if (users > 0) {
                throw new BusinessException("该角色下仍有用户，修改编码会导致用户失去权限，请先调整用户角色");
            }
        }
        // roleCode 是用户与菜单授权的关联键，编辑时保持不可变
        role.setRoleCode(null);
        updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(String id) {
        SysRole role = getById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        if (List.of("ADMIN", "DOCTOR", "MANAGER", "STATISTIC").contains(role.getRoleCode())) {
            throw new BusinessException("系统内置角色不允许删除");
        }
        long users = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRoleCode, role.getRoleCode()));
        if (users > 0) {
            throw new BusinessException("该角色下仍有用户，无法删除");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, id));
        removeById(id);
    }

    @Override
    public List<String> menuIds(String roleId) {
        return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId))
                .stream().map(SysRoleMenu::getMenuId).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(String roleId, List<String> menuIds) {
        if (getById(roleId) == null) {
            throw new BusinessException("角色不存在");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        List<SysMenu> menus = menuMapper.selectBatchIds(menuIds);
        for (SysMenu menu : menus) {
            SysRoleMenu relation = new SysRoleMenu();
            relation.setRoleId(roleId);
            relation.setMenuId(menu.getId());
            roleMenuMapper.insert(relation);
        }
    }
}
