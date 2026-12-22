package com.community.health.controller;

import com.community.health.common.Result;
import com.community.health.security.RequireRole;
import com.community.health.service.StatsService;
import com.community.health.vo.DashboardVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 统计分析看板（F7）
 */
@RestController
@RequestMapping("/api/stats")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String diseaseType) {
        return Result.ok(statsService.dashboard(startDate, endDate, diseaseType));
    }
}
