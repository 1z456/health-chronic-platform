package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 居民健康档案
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resident")
public class Resident extends BaseEntity {

    /** 档案编号，规则 JK + 年月 + 4 位流水 */
    private String archiveNo;

    @NotBlank(message = "居民姓名不能为空")
    private String name;

    /** 1 男 2 女 */
    private Integer gender;

    private LocalDate birthDate;

    @Pattern(regexp = "^$|(^\\d{17}[0-9Xx]$)|(^\\d{15}$)", message = "身份证号格式不正确")
    private String idCard;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String phone;

    private String address;
    /** 既往史 */
    private String pastHistory;
    /** 家族史 */
    private String familyHistory;
    /** 健康标签，多个以英文逗号分隔 */
    private String healthTags;
    private String remark;
}
