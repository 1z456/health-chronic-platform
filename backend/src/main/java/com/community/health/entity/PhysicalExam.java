package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 体检记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("physical_exam")
public class PhysicalExam extends BaseEntity {

    @NotNull(message = "请选择居民")
    private String residentId;

    @NotNull(message = "体检日期不能为空")
    private LocalDate examDate;

    /** 体检 / 门诊 */
    private String examType;

    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bmi;
    /** 收缩压 mmHg */
    private Integer sbp;
    /** 舒张压 mmHg */
    private Integer dbp;
    /** 空腹血糖 mmol/L */
    private BigDecimal fbg;
    /** 糖化血红蛋白 % */
    private BigDecimal hba1c;
    /** 总胆固醇 mmol/L */
    private BigDecimal tc;
    /** 甘油三酯 mmol/L */
    private BigDecimal tg;
    /** 高密度脂蛋白 mmol/L */
    private BigDecimal hdl;
    /** 低密度脂蛋白 mmol/L */
    private BigDecimal ldl;

    /** 1 存在异常 0 正常 */
    private Integer abnormalFlag;
    /** 异常指标，英文逗号分隔 */
    private String abnormalItems;
    private String conclusion;
    private String examiner;

    @TableField(exist = false)
    private String residentName;

    @TableField(exist = false)
    private String archiveNo;
}
