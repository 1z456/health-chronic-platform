package com.community.health.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MenuVO {
    private String id;
    private String parentId;
    private String menuName;
    private String path;
    private String icon;
    private Integer sort;
    private Integer menuType;
    private List<MenuVO> children = new ArrayList<>();
}
