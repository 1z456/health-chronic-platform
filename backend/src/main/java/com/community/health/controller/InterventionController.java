package com.community.health.controller;

import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.entity.InterventionRecord;
import com.community.health.security.RequireRole;
import com.community.health.service.InterventionService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 干预措施记录
 */
@RestController
@RequestMapping("/api/interventions")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class InterventionController {

    private final InterventionService interventionService;

    public InterventionController(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @GetMapping("/by-resident/{residentId}")
    public Result<List<InterventionRecord>> byResident(@PathVariable String residentId) {
        return Result.ok(interventionService.listByResident(residentId));
    }

    @GetMapping("/by-followup/{followupId}")
    public Result<List<InterventionRecord>> byFollowup(@PathVariable String followupId) {
        return Result.ok(interventionService.listByFollowup(followupId));
    }

    @PostMapping
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "干预记录", type = "新增")
    public Result<String> create(@RequestBody InterventionRecord record) {
        return Result.ok("干预措施已记录", interventionService.createIntervention(record));
    }

    @DeleteMapping("/{id}")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "干预记录", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        interventionService.deleteIntervention(id);
        return Result.ok("删除成功", null);
    }
}
