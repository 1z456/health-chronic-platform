package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 随访记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("followup_record")
public class FollowupRecord extends BaseEntity {

    @NotNull(message = "请选择随访计划")
    private String planId;

    private String residentId;
    private String chronicId;

    @NotNull(message = "随访日期不能为空")
    private LocalDate followupDate;

    private String followupType;
    private String symptoms;
    private Integer sbp;
    private Integer dbp;
    private BigDecimal fbg;
    private BigDecimal hba1c;
    private BigDecimal weight;

    /** 服药依从性：规律 / 间断 / 未服药 */
    private String medicationCompliance;

    private String lifestyleGuide;
    private LocalDate nextDate;
    private String doctorName;
    private String remark;

    @TableField(exist = false)
    private String residentName;

    @TableField(exist = false)
    private String archiveNo;

    @TableField(exist = false)
    private String diseaseType;
}
