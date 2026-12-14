package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 慢病档案（高血压/糖尿病等）
 */
@Data
@TableName("chronic_disease")
public class ChronicDisease {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long residentId;      // 居民 ID
    private String diseaseType;   // 病种：HYPERTENSION 高血压 / DIABETES 糖尿病
    private LocalDate diagnoseDate; // 确诊日期
    private String stage;         // 分级/分期
    private String medication;    // 用药情况
    private String notes;         // 备注

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
