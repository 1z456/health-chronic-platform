package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.common.UserContext;
import com.community.health.dto.UserQuery;
import com.community.health.entity.SysRole;
import com.community.health.entity.SysUser;
import com.community.health.mapper.SysRoleMapper;
import com.community.health.mapper.SysUserMapper;
import com.community.health.service.SysUserService;
import com.community.health.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统用户服务
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(SysRoleMapper roleMapper, PasswordEncoder passwordEncoder) {
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public IPage<UserVO> pageQuery(UserQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            wrapper.and(w -> w.like(SysUser::getUsername, kw)
                    .or().like(SysUser::getRealName, kw)
                    .or().like(SysUser::getPhone, kw));
        }
        if (StringUtils.hasText(query.getRoleCode())) {
            wrapper.eq(SysUser::getRoleCode, query.getRoleCode());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        IPage<SysUser> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        Map<String, String> roleNames = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysRole::getRoleCode, SysRole::getRoleName, (a, b) -> a));
        return page.convert(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setRealName(user.getRealName());
            vo.setPhone(user.getPhone());
            vo.setRoleCode(user.getRoleCode());
            vo.setRoleName(roleNames.getOrDefault(user.getRoleCode(), user.getRoleCode()));
            vo.setStatus(user.getStatus());
            vo.setLastLoginTime(user.getLastLoginTime());
            vo.setRemark(user.getRemark());
            return vo;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createUser(SysUser user) {
        user.setId(null);
        long exists = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, user.getUsername()));
        if (exists > 0) {
            throw new BusinessException("账号已存在，请更换账号");
        }
        if (!StringUtils.hasText(user.getRoleCode())) {
            throw new BusinessException("请为用户选择角色");
        }
        if (roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, user.getRoleCode())) == 0) {
            throw new BusinessException("角色不存在，请先在角色管理中创建");
        }
        if (StringUtils.hasText(user.getPassword()) && user.getPassword().length() < 6) {
            throw new BusinessException("初始密码长度不能少于 6 位");
        }
        String password = StringUtils.hasText(user.getPassword()) ? user.getPassword() : DEFAULT_PASSWORD;
        user.setPassword(passwordEncoder.encode(password));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        save(user);
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUser user) {
        SysUser origin = user.getId() == null ? null : getById(user.getId());
        if (origin == null) {
            throw new BusinessException("用户不存在");
        }
        boolean self = user.getId().equals(UserContext.getUserId());
        if (self && user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("不能停用当前登录账号");
        }
        if (self && StringUtils.hasText(user.getRoleCode()) && !user.getRoleCode().equals(origin.getRoleCode())) {
            throw new BusinessException("不能修改当前登录账号的角色");
        }
        if (StringUtils.hasText(user.getRoleCode())) {
            if (roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, user.getRoleCode())) == 0) {
                throw new BusinessException("角色不存在，请先在角色管理中创建");
            }
        }
        if (StringUtils.hasText(user.getPassword()) && user.getPassword().length() < 6) {
            throw new BusinessException("密码长度不能少于 6 位");
        }
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String id, String newPassword) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(
                StringUtils.hasText(newPassword) ? newPassword : DEFAULT_PASSWORD));
        updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(String id) {
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException("不能删除当前登录账号");
        }
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("ADMIN".equals(user.getRoleCode())) {
            long admins = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRoleCode, "ADMIN"));
            if (admins <= 1) {
                throw new BusinessException("系统至少保留一个管理员账号");
            }
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(String id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法");
        }
        if (getById(id) == null) {
            throw new BusinessException("用户不存在");
        }
        if (id.equals(UserContext.getUserId()) && status == 0) {
            throw new BusinessException("不能停用当前登录账号");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        updateById(update);
    }
}
