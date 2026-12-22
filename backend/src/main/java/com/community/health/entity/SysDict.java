package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据字典
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {

    /** 字典类型：disease_type / followup_type / indicator_type 等 */
    private String dictType;
    private String dictCode;
    private String dictName;
    private Integer sort;
    /** 1 启用 0 停用 */
    private Integer status;
}
