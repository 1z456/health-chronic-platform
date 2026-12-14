package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 慢病随访计划
 */
@Data
@TableName("followup_plan")
public class FollowupPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long residentId;
    private Long diseaseId;         // 关联慢病档案
    private LocalDate planDate;      // 计划随访日期
    private String status;           // PENDING / DONE / OVERDUE
    private String content;          // 随访内容
    private Long doctorId;

    private LocalDateTime createTime;
    private LocalDateTime finishTime;

    @TableLogic
    private Integer deleted;
}
