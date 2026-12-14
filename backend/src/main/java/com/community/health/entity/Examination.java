package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体检 / 随访测量数据
 */
@Data
@TableName("examination")
public class Examination {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long residentId;
    private LocalDate examDate;       // 测量日期
    private Double height;           // 身高 cm
    private Double weight;            // 体重 kg
    private Double systolic;          // 收缩压 mmHg
    private Double diastolic;          // 舒张压 mmHg
    private Double bloodSugar;         // 空腹血糖 mmol/L
    private Double bmi;                // BMI
    private String remark;

    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
