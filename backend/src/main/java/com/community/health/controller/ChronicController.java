package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.common.Result;
import com.community.health.entity.ChronicDisease;
import com.community.health.service.ChronicDiseaseService;
import org.springframework.web.bind.annotation.*;

/**
 * 慢病档案管理
 */
@RestController
@RequestMapping("/chronic")
public class ChronicController {

    private final ChronicDiseaseService chronicService;

    public ChronicController(ChronicDiseaseService chronicService) {
        this.chronicService = chronicService;
    }

    @GetMapping("/page")
    public Result<IPage<ChronicDisease>> page(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String diseaseType,
                                              @RequestParam(required = false) Long residentId) {
        return Result.success(chronicService.pageList(pageNum, pageSize, diseaseType, residentId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody ChronicDisease disease) {
        chronicService.save(disease);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ChronicDisease disease) {
        chronicService.updateById(disease);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        chronicService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<ChronicDisease> getById(@PathVariable Long id) {
        return Result.success(chronicService.getById(id));
    }
}
