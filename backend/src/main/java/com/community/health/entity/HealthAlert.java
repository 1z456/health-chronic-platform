package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 健康预警
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("health_alert")
public class HealthAlert extends BaseEntity {

    private String residentId;
    /** 体检 / 随访 */
    private String sourceType;
    private String sourceId;
    private String indicator;
    private String indicatorValue;
    private String referenceRange;
    /** 高 / 中 / 低 */
    private String alertLevel;
    /** 待处置 / 已处置 / 已忽略 */
    private String status;
    private String handleUser;
    private LocalDateTime handleTime;
    private String handleRemark;

    @TableField(exist = false)
    private String residentName;

    @TableField(exist = false)
    private String archiveNo;
}
