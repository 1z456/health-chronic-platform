package com.community.health.dto;

import com.community.health.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ResidentQuery extends PageQuery {
    /** 姓名 / 档案编号 / 身份证号 / 电话 模糊检索 */
    private String keyword;
    private Integer gender;
    private String healthTag;
}
