package com.community.health.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单权限
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    private String parentId;
    private String menuName;
    private String path;
    private String icon;
    private Integer sort;
    /** 0 目录 1 菜单 2 按钮 */
    private Integer menuType;
    private String permission;

    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();
}
