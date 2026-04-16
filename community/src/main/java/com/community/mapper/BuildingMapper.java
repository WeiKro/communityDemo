package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.Building;
import org.apache.ibatis.annotations.Mapper;

/**
 * 楼栋Mapper接口
 */
@Mapper
public interface BuildingMapper extends BaseMapper<Building> {
}

