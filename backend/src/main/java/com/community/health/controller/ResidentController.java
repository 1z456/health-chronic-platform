package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.ResidentQuery;
import com.community.health.entity.Resident;
import com.community.health.security.RequireRole;
import com.community.health.service.ResidentService;
import com.community.health.vo.ResidentDetailVO;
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
 * 居民健康档案（F2）
 */
@RestController
@RequestMapping("/api/residents")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class ResidentController {

    private final ResidentService residentService;

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    @GetMapping("/page")
    public Result<IPage<Resident>> page(ResidentQuery query) {
        return Result.ok(residentService.pageQuery(query));
    }

    @GetMapping("/options")
    public Result<List<Map<String, Object>>> options(@RequestParam(required = false) String keyword) {
        return Result.ok(residentService.options(keyword));
    }

    @GetMapping("/{id}")
    public Result<ResidentDetailVO> detail(@PathVariable String id) {
        return Result.ok(residentService.detail(id));
    }

    @GetMapping("/by-archive/{archiveNo}")
    public Result<Resident> byArchive(@PathVariable String archiveNo) {
        return Result.ok(residentService.getByArchiveNo(archiveNo));
    }

    @PostMapping
    @RequireRole("DOCTOR")
    @OpLog(module = "居民健康档案", type = "新增")
    public Result<String> create(@Valid @RequestBody Resident resident) {
        return Result.ok("建档成功", residentService.createResident(resident));
    }

    @PutMapping("/{id}")
    @RequireRole("DOCTOR")
    @OpLog(module = "居民健康档案", type = "修改")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody Resident resident) {
        resident.setId(id);
        residentService.updateResident(resident);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("DOCTOR")
    @OpLog(module = "居民健康档案", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        residentService.deleteResident(id);
        return Result.ok("删除成功", null);
    }
}
