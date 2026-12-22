package com.community.health.controller;

import com.community.health.common.Result;
import com.community.health.entity.SysDict;
import com.community.health.security.RequireRole;
import com.community.health.service.SysDictService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公共字典查询：供各业务页面下拉框使用
 */
@RestController
@RequestMapping("/api/dicts")
@RequireRole({"ADMIN", "DOCTOR", "MANAGER", "STATISTIC"})
public class CommonDictController {

    private final SysDictService dictService;

    public CommonDictController(SysDictService dictService) {
        this.dictService = dictService;
    }

    @GetMapping("/{dictType}")
    public Result<List<SysDict>> list(@PathVariable String dictType) {
        return Result.ok(dictService.listByType(dictType));
    }
}
