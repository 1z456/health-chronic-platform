package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 居民健康档案
 */
@Data
@TableName("resident")
public class Resident {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;          // 姓名
    private String idCard;       // 身份证
    private String gender;        // 性别：男/女
    private LocalDate birthDate;  // 出生日期
    private String phone;
    private String address;       // 住址
    private String bloodType;     // 血型
    private String allergicHistory; // 过敏史
    private String familyHistory;  // 家族病史
    private Long doctorId;        // 责任医生

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
