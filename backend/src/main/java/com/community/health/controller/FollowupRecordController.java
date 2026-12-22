package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.RecordQuery;
import com.community.health.entity.FollowupRecord;
import com.community.health.security.RequireRole;
import com.community.health.service.FollowupRecordService;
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

/**
 * 随访记录与干预（F6）
 */
@RestController
@RequestMapping("/api/followup-records")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class FollowupRecordController {

    private final FollowupRecordService recordService;

    public FollowupRecordController(FollowupRecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping("/page")
    public Result<IPage<FollowupRecord>> page(RecordQuery query) {
        return Result.ok(recordService.pageQuery(query));
    }

    @GetMapping("/by-plan/{planId}")
    public Result<List<FollowupRecord>> byPlan(@PathVariable String planId) {
        return Result.ok(recordService.listByPlan(planId));
    }

    @PostMapping
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "随访记录", type = "新增")
    public Result<String> create(@Valid @RequestBody FollowupRecord record) {
        return Result.ok("随访记录登记成功", recordService.createRecord(record));
    }

    @PutMapping("/{id}")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "随访记录", type = "修改")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody FollowupRecord record) {
        record.setId(id);
        recordService.updateRecord(record);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "随访记录", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        recordService.deleteRecord(id);
        return Result.ok("删除成功", null);
    }
}
