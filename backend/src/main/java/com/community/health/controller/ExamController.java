package com.community.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.health.aspect.OpLog;
import com.community.health.common.Result;
import com.community.health.dto.ExamQuery;
import com.community.health.entity.PhysicalExam;
import com.community.health.security.RequireRole;
import com.community.health.service.ExamService;
import com.community.health.vo.ImportResultVO;
import com.community.health.vo.TrendPointVO;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 体检数据管理（F3）
 */
@RestController
@RequestMapping("/api/exams")
@RequireRole({"DOCTOR", "MANAGER", "STATISTIC"})
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/page")
    public Result<IPage<PhysicalExam>> page(ExamQuery query) {
        return Result.ok(examService.pageQuery(query));
    }

    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(@RequestParam String residentId) {
        return Result.ok(examService.trend(residentId));
    }

    @PostMapping
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "体检数据", type = "新增")
    public Result<String> create(@Valid @RequestBody PhysicalExam exam) {
        return Result.ok("体检记录已保存", examService.createExam(exam));
    }

    @PutMapping("/{id}")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "体检数据", type = "修改")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody PhysicalExam exam) {
        exam.setId(id);
        examService.updateExam(exam);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "体检数据", type = "删除")
    public Result<Void> delete(@PathVariable String id) {
        examService.deleteExam(id);
        return Result.ok("删除成功", null);
    }

    @PostMapping("/import")
    @RequireRole({"DOCTOR", "MANAGER"})
    @OpLog(module = "体检数据", type = "导入")
    public Result<ImportResultVO> importExcel(@RequestParam("file") MultipartFile file) {
        ImportResultVO result = examService.importExcel(file);
        return Result.ok("导入完成：成功 " + result.getSuccess() + " 条，失败 " + result.getFailed() + " 条", result);
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> template() {
        byte[] bytes = examService.buildTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=exam-import-template.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }
}
