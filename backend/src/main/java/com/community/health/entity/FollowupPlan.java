package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 随访计划
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("followup_plan")
public class FollowupPlan extends BaseEntity {

    @NotNull(message = "请选择慢病档案")
    private String chronicId;

    @NotNull(message = "请选择居民")
    private String residentId;

    /** 随访周期描述：每季度一次 / 每月一次 / 每半年一次 */
    private String cycleType;

    /** 周期天数，用于自动推算下次随访日期 */
    private Integer cycleDays;

    /** 随访方式：门诊 / 电话 / 上门 */
    private String followupType;

    private String doctorName;
    private LocalDate startDate;
    private LocalDate endDate;

    /** 下次随访日期，到期提醒依据 */
    private LocalDate nextDate;

    /** 待执行 / 进行中 / 已完成 / 已中止 */
    private String status;

    private String remark;

    @TableField(exist = false)
    private String residentName;

    @TableField(exist = false)
    private String archiveNo;

    @TableField(exist = false)
    private String diseaseType;

    @TableField(exist = false)
    private String phone;
}
