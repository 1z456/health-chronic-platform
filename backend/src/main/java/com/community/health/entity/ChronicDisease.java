package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 慢病档案
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chronic_disease")
public class ChronicDisease extends BaseEntity {

    @NotNull(message = "请选择居民")
    private String residentId;

    /** 病种：高血压 / 糖尿病，可由字典扩展 */
    @NotBlank(message = "病种不能为空")
    private String diseaseType;

    /** 分级分期：1 级 / 2 级 / 3 级，糖尿病为 低危 / 中危 / 高危 */
    private String grade;

    private LocalDate diagnoseDate;

    /** 管理中 / 已结案 / 已转诊 */
    private String manageStatus;

    private String doctorName;
    private String remark;

    @TableField(exist = false)
    private String residentName;

    @TableField(exist = false)
    private String archiveNo;

    @TableField(exist = false)
    private Integer gender;
}
