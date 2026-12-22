package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.common.Result;
import com.community.health.dto.LogQuery;
import com.community.health.entity.SysLog;
import com.community.health.security.RequireRole;
import com.community.health.service.SysLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统管理 - 操作日志（F8）
 */
@RestController
@RequestMapping("/api/system/logs")
@RequireRole("ADMIN")
public class SysLogController {

    private final SysLogService logService;

    public SysLogController(SysLogService logService) {
        this.logService = logService;
    }

    @GetMapping("/page")
    public Result<IPage<SysLog>> page(LogQuery query) {
        return Result.ok(logService.pageQuery(query));
    }
}
