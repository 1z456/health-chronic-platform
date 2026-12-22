package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.AlertQuery;
import com.community.health.dto.HandleAlertRequest;
import com.community.health.entity.HealthAlert;
import com.community.health.security.RequireRole;
import com.community.health.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康预警
 */
@RestController
@RequestMapping("/api/alerts")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/page")
    public Result<IPage<HealthAlert>> page(AlertQuery query) {
        return Result.ok(alertService.pageQuery(query));
    }

    @GetMapping("/pending-count")
    public Result<Long> pendingCount() {
        return Result.ok(alertService.countPending());
    }

    @PutMapping("/{id}/handle")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "健康预警", type = "处置")
    public Result<Void> handle(@PathVariable String id, @Valid @RequestBody HandleAlertRequest request) {
        alertService.handle(id, request);
        return Result.ok("预警已处置", null);
    }
}
