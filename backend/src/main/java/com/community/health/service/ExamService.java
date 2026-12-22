package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.ExamQuery;
import com.community.health.entity.PhysicalExam;
import com.community.health.vo.ImportResultVO;
import com.community.health.vo.TrendPointVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ExamService extends IService<PhysicalExam> {

    IPage<PhysicalExam> pageQuery(ExamQuery query);

    String createExam(PhysicalExam exam);

    void updateExam(PhysicalExam exam);

    void deleteExam(String id);

    List<TrendPointVO> trend(String residentId);

    ImportResultVO importExcel(MultipartFile file);

    byte[] buildTemplate();
}
