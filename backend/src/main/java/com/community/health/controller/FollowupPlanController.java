package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.PlanQuery;
import com.community.health.entity.FollowupPlan;
import com.community.health.security.RequireRole;
import com.community.health.service.FollowupPlanService;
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

import java.util.List;
import java.util.Map;

/**
 * 随访计划（F5）
 */
@RestController
@RequestMapping("/api/followup-plans")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class FollowupPlanController {

    private final FollowupPlanService planService;

    public FollowupPlanController(FollowupPlanService planService) {
        this.planService = planService;
    }

    @GetMapping("/page")
    public Result<IPage<FollowupPlan>> page(PlanQuery query) {
        return Result.ok(planService.pageQuery(query));
    }

    @GetMapping("/{id}")
    public Result<FollowupPlan> detail(@PathVariable String id) {
        return Result.ok(planService.detail(id));
    }

    @GetMapping("/due")
    public Result<List<FollowupPlan>> due(@RequestParam(defaultValue = "7") int days) {
        return Result.ok(planService.dueList(days));
    }

    @GetMapping("/summary")
    public Result<Map<String, Long>> summary() {
        return Result.ok(planService.statusSummary());
    }

    @PostMapping
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "随访计划", type = "新增")
    public Result<String> create(@Valid @RequestBody FollowupPlan plan) {
        return Result.ok("随访计划创建成功", planService.createPlan(plan));
    }

    @PutMapping("/{id}")
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "随访计划", type = "修改")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody FollowupPlan plan) {
        plan.setId(id);
        planService.updatePlan(plan);
        return Result.ok("保存成功", null);
    }

    @PutMapping("/{id}/abort")
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "随访计划", type = "中止")
    public Result<Void> abort(@PathVariable String id) {
        planService.abortPlan(id);
        return Result.ok("计划已中止", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "随访计划", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        planService.deletePlan(id);
        return Result.ok("删除成功", null);
    }
}
