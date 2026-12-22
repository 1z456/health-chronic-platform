package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.health.common.BusinessException;
import com.community.health.common.LoginUser;
import com.community.health.common.UserContext;
import com.community.health.dto.LoginRequest;
import com.community.health.dto.PasswordRequest;
import com.community.health.entity.SysLog;
import com.community.health.entity.SysMenu;
import com.community.health.entity.SysRole;
import com.community.health.entity.SysRoleMenu;
import com.community.health.entity.SysUser;
import com.community.health.mapper.SysLogMapper;
import com.community.health.mapper.SysMenuMapper;
import com.community.health.mapper.SysRoleMapper;
import com.community.health.mapper.SysRoleMenuMapper;
import com.community.health.mapper.SysUserMapper;
import com.community.health.security.JwtUtil;
import com.community.health.service.AuthService;
import com.community.health.vo.LoginVO;
import com.community.health.vo.MenuVO;
import com.community.health.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 认证与权限服务
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysLogMapper logMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(SysUserMapper userMapper, SysRoleMapper roleMapper, SysMenuMapper menuMapper,
                           SysRoleMenuMapper roleMenuMapper, SysLogMapper logMapper,
                           PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.menuMapper = menuMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.logMapper = logMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(LoginRequest request) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()), false);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            writeLoginLog(user, request.getUsername(), 0, "账号或密码错误");
            throw new BusinessException(401, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            writeLoginLog(user, request.getUsername(), 0, "账号已停用");
            throw new BusinessException(403, "账号已停用，请联系系统管理员");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, user.getRoleCode()), false);

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(),
                user.getRoleCode(), role == null ? user.getRoleCode() : role.getRoleName());

        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generate(loginUser));
        vo.setExpiresIn(jwtUtil.getExpireSeconds());
        vo.setUser(toUserVO(user, role == null ? null : role.getRoleName()));
        vo.setMenus(menus(user.getRoleCode()));
        writeLoginLog(user, user.getUsername(), 1, "登录成功");
        return vo;
    }

    @Override
    public UserVO currentUser() {
        String userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "登录状态已失效，请重新登录");
        }
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, user.getRoleCode()), false);
        return toUserVO(user, role == null ? user.getRoleCode() : role.getRoleName());
    }

    @Override
    public List<MenuVO> menus(String roleCode) {
        List<SysMenu> menus;
        if ("ADMIN".equals(roleCode)) {
            menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .in(SysMenu::getMenuType, 0, 1)
                    .orderByAsc(SysMenu::getSort));
        } else {
            SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, roleCode), false);
            if (role == null) {
                return new ArrayList<>();
            }
            List<String> menuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                            .eq(SysRoleMenu::getRoleId, role.getId()))
                    .stream().map(SysRoleMenu::getMenuId).toList();
            if (menuIds.isEmpty()) {
                return new ArrayList<>();
            }
            menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .in(SysMenu::getId, menuIds)
                    .in(SysMenu::getMenuType, 0, 1)
                    .orderByAsc(SysMenu::getSort));
        }
        return buildTree(menus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordRequest request) {
        SysUser user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(update);
    }

    private List<MenuVO> buildTree(List<SysMenu> menus) {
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
        roots.sort((a, b) -> Integer.compare(
                a.getSort() == null ? 0 : a.getSort(), b.getSort() == null ? 0 : b.getSort()));
        return roots;
    }

    private UserVO toUserVO(SysUser user, String roleName) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setRoleCode(user.getRoleCode());
        vo.setRoleName(roleName);
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setRemark(user.getRemark());
        return vo;
    }

    private void writeLoginLog(SysUser user, String username, int status, String content) {
        try {
            SysLog log = new SysLog();
            log.setUserId(user == null ? null : user.getId());
            log.setUsername(username);
            log.setModule("认证与权限");
            log.setOperationType("登录");
            log.setContent(content);
            log.setRequestUrl("/api/auth/login");
            log.setRequestMethod("POST");
            log.setCostTime(0L);
            log.setStatus(status);
            logMapper.insert(log);
        } catch (Exception ignored) {
            // 日志失败不影响登录主流程
        }
    }
}
