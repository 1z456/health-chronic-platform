package com.community.health.controller;

import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.entity.SysRole;
import com.community.health.security.RequireRole;
import com.community.health.service.SysMenuService;
import com.community.health.service.SysRoleService;
import com.community.health.vo.MenuVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 系统管理 - 角色与菜单授权（F8）
 */
@RestController
@RequestMapping("/api/system")
@RequireRole("ADMIN")
public class SysRoleController {

    private final SysRoleService roleService;
    private final SysMenuService menuService;

    public SysRoleController(SysRoleService roleService, SysMenuService menuService) {
        this.roleService = roleService;
        this.menuService = menuService;
    }

    @GetMapping("/roles")
    public Result<List<SysRole>> roles() {
        return Result.ok(roleService.listAll());
    }

    @GetMapping("/menus/tree")
    public Result<List<MenuVO>> menuTree() {
        return Result.ok(menuService.tree());
    }

    @GetMapping("/roles/{id}/menus")
    public Result<List<String>> roleMenus(@PathVariable String id) {
        return Result.ok(roleService.menuIds(id));
    }

    @PutMapping("/roles/{id}/menus")
    @OpLog(module = "系统管理-角色", type = "菜单授权")
    public Result<Void> assignMenus(@PathVariable String id, @RequestBody Map<String, List<String>> body) {
        roleService.assignMenus(id, body.get("menuIds"));
        return Result.ok("授权成功", null);
    }

    @PostMapping("/roles")
    @OpLog(module = "系统管理-角色", type = "新增")
    public Result<String> createRole(@Valid @RequestBody SysRole role) {
        return Result.ok("角色创建成功", roleService.createRole(role));
    }

    @PutMapping("/roles/{id}")
    @OpLog(module = "系统管理-角色", type = "修改")
    public Result<Void> updateRole(@PathVariable String id, @Valid @RequestBody SysRole role) {
        role.setId(id);
        roleService.updateRole(role);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/roles/{id}")
    @OpLog(module = "系统管理-角色", type = "删除")
    public Result<Void> deleteRole(@PathVariable String id) {
        roleService.deleteRole(id);
        return Result.ok("删除成功", null);
    }
}
