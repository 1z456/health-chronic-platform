package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.UserQuery;
import com.community.health.entity.SysUser;
import com.community.health.security.RequireRole;
import com.community.health.service.SysUserService;
import com.community.health.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统管理 - 用户管理（F8）
 */
@RestController
@RequestMapping("/api/system/users")
@RequireRole("ADMIN")
public class SysUserController {

    private final SysUserService userService;

    public SysUserController(SysUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/page")
    public Result<IPage<UserVO>> page(UserQuery query) {
        return Result.ok(userService.pageQuery(query));
    }

    @PostMapping
    @OpLog(module = "系统管理-用户", type = "新增")
    public Result<String> create(@Valid @RequestBody SysUser user) {
        return Result.ok("用户创建成功", userService.createUser(user));
    }

    @PutMapping("/{id}")
    @OpLog(module = "系统管理-用户", type = "修改")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody SysUser user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.ok("保存成功", null);
    }

    @PutMapping("/{id}/status")
    @OpLog(module = "系统管理-用户", type = "启停")
    public Result<Void> changeStatus(@PathVariable String id, @RequestParam Integer status) {
        userService.changeStatus(id, status);
        return Result.ok(status == 1 ? "账号已启用" : "账号已停用", null);
    }

    @PutMapping("/{id}/password")
    @OpLog(module = "系统管理-用户", type = "重置密码")
    public Result<Void> resetPassword(@PathVariable String id,
                                      @RequestParam(required = false) String password) {
        userService.resetPassword(id, password);
        return Result.ok("密码已重置为初始密码 123456", null);
    }

    @DeleteMapping("/{id}")
    @OpLog(module = "系统管理-用户", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        userService.deleteUser(id);
        return Result.ok("删除成功", null);
    }
}
