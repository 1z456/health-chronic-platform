package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 干预记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intervention_record")
public class InterventionRecord extends BaseEntity {

    private String residentId;
    /** 关联随访记录，可为空（来源于预警处置） */
    private String followupId;
    /** 用药调整 / 饮食指导 / 运动指导 / 转诊建议 / 健康教育 */
    private String interventionType;
    private String content;
    private String effect;
    private LocalDate interventionDate;
    private String doctorName;

    @TableField(exist = false)
    private String residentName;
}
