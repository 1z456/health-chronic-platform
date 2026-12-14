package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.common.Result;
import com.community.health.entity.FollowupPlan;
import com.community.health.service.FollowupPlanService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 慢病随访计划
 */
@RestController
@RequestMapping("/followup")
public class FollowupController {

    private final FollowupPlanService followupService;

    public FollowupController(FollowupPlanService followupService) {
        this.followupService = followupService;
    }

    @GetMapping("/page")
    public Result<IPage<FollowupPlan>> page(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) Long residentId) {
        return Result.success(followupService.pageList(pageNum, pageSize, status, residentId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody FollowupPlan plan) {
        plan.setStatus("PENDING");
        followupService.save(plan);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody FollowupPlan plan) {
        followupService.updateById(plan);
        return Result.success();
    }

    /**
     * 完成随访
     */
    @PutMapping("/done/{id}")
    public Result<Void> finish(@PathVariable Long id) {
        FollowupPlan plan = followupService.getById(id);
        plan.setStatus("DONE");
        plan.setFinishTime(LocalDateTime.now());
        followupService.updateById(plan);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        followupService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<FollowupPlan> getById(@PathVariable Long id) {
        return Result.success(followupService.getById(id));
    }
}
