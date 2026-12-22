package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.ChronicQuery;
import com.community.health.entity.ChronicDisease;
import com.community.health.security.RequireRole;
import com.community.health.service.ChronicService;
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
 * 慢病管理（F4）
 */
@RestController
@RequestMapping("/api/chronics")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class ChronicController {

    private final ChronicService chronicService;

    public ChronicController(ChronicService chronicService) {
        this.chronicService = chronicService;
    }

    @GetMapping("/page")
    public Result<IPage<ChronicDisease>> page(ChronicQuery query) {
        return Result.ok(chronicService.pageQuery(query));
    }

    @GetMapping("/by-resident/{residentId}")
    public Result<List<ChronicDisease>> byResident(@PathVariable String residentId) {
        return Result.ok(chronicService.listByResident(residentId));
    }

    @PostMapping
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "慢病管理", type = "新增")
    public Result<String> create(@Valid @RequestBody ChronicDisease chronic) {
        return Result.ok("慢病建档成功", chronicService.createChronic(chronic));
    }

    @PutMapping("/{id}")
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "慢病管理", type = "修改")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody ChronicDisease chronic) {
        chronic.setId(id);
        chronicService.updateChronic(chronic);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole({"MANAGER", "DOCTOR"})
    @OpLog(module = "慢病管理", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        chronicService.deleteChronic(id);
        return Result.ok("删除成功", null);
    }
}
