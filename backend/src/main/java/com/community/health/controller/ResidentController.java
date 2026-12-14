package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.common.Result;
import com.community.health.entity.Resident;
import com.community.health.service.ResidentService;
import org.springframework.web.bind.annotation.*;

/**
 * 居民档案管理
 */
@RestController
@RequestMapping("/resident")
public class ResidentController {

    private final ResidentService residentService;

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    @GetMapping("/page")
    public Result<IPage<Resident>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "10") int pageSize,
                                        @RequestParam(required = false) String keyword) {
        return Result.success(residentService.pageList(pageNum, pageSize, keyword));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Resident resident) {
        residentService.save(resident);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Resident resident) {
        residentService.updateById(resident);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        residentService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Resident> getById(@PathVariable Long id) {
        return Result.success(residentService.getById(id));
    }
}
