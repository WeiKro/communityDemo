package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.Owner;
import org.apache.ibatis.annotations.Mapper;

/**
 * 业主Mapper接口
 */
@Mapper
public interface OwnerMapper extends BaseMapper<Owner> {
}

