package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.common.Result;
import com.community.health.entity.Examination;
import com.community.health.service.ExaminationService;
import org.springframework.web.bind.annotation.*;

/**
 * 体检 / 测量数据
 */
@RestController
@RequestMapping("/examination")
public class ExaminationController {

    private final ExaminationService examinationService;

    public ExaminationController(ExaminationService examinationService) {
        this.examinationService = examinationService;
    }

    @GetMapping("/page")
    public Result<IPage<Examination>> page(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @RequestParam(required = false) Long residentId) {
        return Result.success(examinationService.pageList(pageNum, pageSize, residentId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Examination exam) {
        // 自动计算 BMI = 体重 / (身高/100)^2
        if (exam.getHeight() != null && exam.getWeight() != null && exam.getHeight() > 0) {
            double m = exam.getHeight() / 100.0;
            exam.setBmi(Math.round(exam.getWeight() / (m * m) * 100.0) / 100.0);
        }
        examinationService.save(exam);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Examination exam) {
        examinationService.updateById(exam);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        examinationService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Examination> getById(@PathVariable Long id) {
        return Result.success(examinationService.getById(id));
    }
}
