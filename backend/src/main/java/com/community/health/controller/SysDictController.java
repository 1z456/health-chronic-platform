package com.community.health.controller;

import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.entity.SysDict;
import com.community.health.security.RequireRole;
import com.community.health.service.SysDictService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 系统管理 - 数据字典（F8）
 */
@RestController
@RequestMapping("/api/system/dicts")
@RequireRole("ADMIN")
public class SysDictController {

    private final SysDictService dictService;

    public SysDictController(SysDictService dictService) {
        this.dictService = dictService;
    }

    @GetMapping
    public Result<List<SysDict>> list(@RequestParam(required = false) String dictType) {
        return Result.ok(dictService.listAll(dictType));
    }

    @PostMapping
    @OpLog(module = "系统管理-字典", type = "新增")
    public Result<String> create(@RequestBody SysDict dict) {
        return Result.ok("字典项已新增", dictService.saveDict(dict));
    }

    @PutMapping("/{id}")
    @OpLog(module = "系统管理-字典", type = "修改")
    public Result<Void> update(@PathVariable String id, @RequestBody SysDict dict) {
        dict.setId(id);
        dictService.updateDict(dict);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @OpLog(module = "系统管理-字典", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        dictService.deleteDict(id);
        return Result.ok("删除成功", null);
    }
}
