package com.community.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.health.entity.Resident;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 居民档案 Mapper
 */
@Mapper
public interface ResidentMapper extends BaseMapper<Resident> {

    /**
     * 查询指定前缀下最大的档案编号，用于生成流水号
     */
    @Select("select max(archive_no) from resident where archive_no like concat(#{prefix}, '%')")
    String selectMaxArchiveNo(@Param("prefix") String prefix);
}
