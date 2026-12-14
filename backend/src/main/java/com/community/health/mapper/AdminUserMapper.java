package com.community.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.health.entity.AdminUser;
import org.apache.ibatis.annotations.Select;

public interface AdminUserMapper extends BaseMapper<AdminUser> {

    @Select("SELECT * FROM admin_user WHERE username = #{username} AND deleted = 0")
    AdminUser findByUsername(String username);
}
