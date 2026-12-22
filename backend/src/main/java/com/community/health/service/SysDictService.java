package com.community.health.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.SysDict;

import java.util.List;

public interface SysDictService extends IService<SysDict> {

    List<SysDict> listByType(String dictType);

    List<SysDict> listAll(String dictType);

    String saveDict(SysDict dict);

    void updateDict(SysDict dict);

    void deleteDict(String id);
}
